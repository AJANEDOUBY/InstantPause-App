# Zen engagement — délai de sortie (1.9.0 Beta)

*Spec courte, 23 décembre 2026. Approche 1 retenue après arbitrage ; paramètres
figés le 23 décembre. Aucune ligne de code produit avant approbation du plan.*

## Intention et pourquoi

Scénario à l'origine de la demande : « je mets Zen pour 8 h et, une fois que je vais
bien ou pas bien, je veux appeler : la solution simple pour moi, c'est de désinstaller ».
Le code de protection ne s'applique qu'aux gestes faits **dans l'app** ; la
désinstallation est donc un contournement gratuit, et un Zen de 8 h n'est qu'une
convention.

Le projet assume déjà de ne pas être un coffre-fort (`SECURITY.md` : « garde-fou, pas
coffre-fort »), et `notes-1.7.0.md` explique pourquoi l'administrateur d'appareil a
été retiré : Google Play considère comme abusif un admin dont la seule fonction est de
bloquer la désinstallation, et il ne valait de toute façon que « deux taps de friction ».
**Aucune app grand public ne peut exiger son code pour se désinstaller.**

L'objectif n'est donc pas de fermer la désinstallation, mais de faire en sorte que
**la sortie normale, dans l'app, demande plus qu'une impulsion** : pendant une fenêtre
choisie à l'avance, même avec le code, on ne peut ni arrêter ni raccourcir le Zen.

## Arbitrage du 23 décembre 2026

| Paramètre | Valeur retenue |
|---|---|
| Paliers | **Tout de suite**, **30 min**, **2 h**, **Jusqu'à l'échéance** (les trois paliers d'engagement sont 30 min / 2 h / échéance) |
| Défaut | **30 min** (présélectionné, donc protecteur sans y penser ; « Tout de suite » reste le désengagement explicite) |
| Emplacement | **Dialogue ouvert à l'appui sur une puce de durée**, sur les deux cartes ; plus de rangée de puces permanente |

## Objectifs

- À chaque démarrage d'un Zen, afficher un dialogue « Sortie possible après » avec les
  quatre choix, 30 min présélectionné, puis démarrer le Zen avec le délai choisi.
- Pendant ce délai, bloquer `cancelZenMode()`, `stopIncomingSilence()` **et** tout
  raccourcissement du Zen, y compris après saisie correcte du code. Le code redevient
  nécessaire une fois le délai écoulé (deux portes successives : temps, puis code).
- Laisser **prolonger** le Zen librement : renforcer la protection n'a jamais demandé le code.
- Garder le délai après un redémarrage et après une mort du process.
- Afficher l'heure de sortie possible et désactiver les commandes de sortie, pour que
  l'attente soit lisible et non punitive.

## Non-objectifs / anti-objectifs

- **Ne pas** empêcher la désinstallation, ni ajouter une permission, un rôle, un
  administrateur d'appareil ou un service. La désinstallation reste l'échappatoire et
  doit être dite telle quelle dans l'interface.
- **Ne pas** étendre le délai aux plages, aux contacts autorisés, au rôle de filtrage,
  au `READ_CONTACTS`, à l'option « Silence pendant la pause » ou aux réglages système.
- **Ne pas** toucher aux numéros d'urgence : le fail-open de `ShouldBlockCallUseCase`
  reste inchangé.
- **Ne pas** modifier `ZEN_PRESETS` (4/6/8/10/12 h), `DndController`, les alarmes de
  transition ou la politique de confidentialité (simple horodatage dans les
  préférences privées, déjà couvert par la ligne « Réglages »).
- **Ne pas** faire du délai une punition : pas de compte à rebours anxiogène, pas de
  message culpabilisant.

## Contraintes

- Deux cartes activent le même Zen (`ZenModeCard` et `IncomingSilenceCard` appellent
  toutes deux `onActivate(durationMs)`). Une seule échéance, un seul propriétaire DND,
  une seule alarme : **un seul délai de sortie partagé**. Le dialogue est commun aux
  deux cartes.
- Depuis le correctif `e80a0d0`, la carte entrante n'a plus de bouton « Arrêter le
  mode Zen » : son **switch** appelle `stopIncomingSilence()` via `guard()`. Ce switch
  doit aussi être désactivé pendant le délai.
- Base de temps : même base murale que `emergency_until_wall_ms`. Un délai en
  `elapsedRealtime` serait remis à zéro au redémarrage ; le changement manuel d'heure
  est une limite déjà acceptée pour l'échéance Zen elle-même.
- Parité des 5 langues : mêmes clés, mêmes placeholders, libellés courts.

## Approches considérées

| # | Approche | Verdict |
|---|---|---|
| 1 | **Délai de sortie dans l'app** (cette spec) | **Retenue** : s'appuie sur `guard()` / `shortensCurrentZen()`, aucune permission, aucun risque Play |
| 2 | Engagement externe (code confié, compte supervisé / device owner) | Écartée : change la confiance du téléphone entier, hors périmètre de l'app |
| 3 | Ancien `DeviceAdminReceiver` réservé à l'APK hors Play | Écartée : deux builds, deux jeux de docs, toujours contournable en deux taps, et contraire à la décision 1.7.0 |

## Conception

### État

`ProtectionPrefs` : `zen_exit_after_wall_ms` (`long`, absolu, 0/absent = pas de délai),
avec `Flow<Long>`, `getZenExitAfter()`, `setZenExitAfter()`, suppression dans
`clearEmergency()` — ce qui couvre déjà `cancelZenMode()` et `stopIncomingSilence()`.
Même DataStore privé, même base de temps que l'échéance Zen.

### Politique pure, testable

`domain/protection/ZenExitPolicy` :

```
const val END_OF_ZEN = -1L                 // sentinelle « jusqu'à l'échéance »
const val DEFAULT_DELAY_MS = 30 * 60 * 1000L
val TIERS = listOf(0L, DEFAULT_DELAY_MS, 2 * 60 * 60 * 1000L, END_OF_ZEN)

isExitLocked(nowMs, exitAfterMs) = exitAfterMs > nowMs

scheduleExitAfter(nowMs, zenEndMs, delayMs) =
    0                           si delayMs == 0L
    zenEndMs                    si delayMs == END_OF_ZEN
    min(nowMs + delayMs, zenEndMs)   sinon
```

Le clamp garantit qu'un délai ne dépasse jamais la fin du Zen.

### ViewModel (porte, pas seulement l'UI)

`ScheduleViewModel` expose `zenExitAfter: StateFlow<Long>` (comme `emergencyUntil`).

- `activateZenMode(durationMs, exitDelayMs = ZenExitPolicy.DEFAULT_DELAY_MS)` : calcule
  `end`, refuse un `end` **inférieur** à l'échéance en cours si `isExitLocked` est vrai,
  écrit `emergencyUntil` puis `zen_exit_after_wall_ms`, `syncDnd()`,
  `rescheduleAlarms()`.
- `cancelZenMode()` et `stopIncomingSilence()` : refusent si `isExitLocked`.
- Le verrou est donc effectif quel que soit l'appelant, pas seulement depuis l'écran.

### Ce que voit l'utilisateur

Appui sur une puce « 8 h » (sur l'une ou l'autre carte) :

```
Sortie possible après
( ) Tout de suite
(•) 30 min
( ) 2 h
( ) Jusqu'à l'échéance
La désinstallation reste possible.
                                  [ Annuler ]  [ Démarrer ]
```

Zen actif et verrouillé, sur **les deux** cartes :

```
Zen jusqu'à 23:47 · Sortie possible à 22:47
[ Arrêter le Zen ]  (désactivé, carte sortante)
[ switch ]          (désactivé, carte entrante)
```

Le raccourcissement par puce reste soumis au code (`shortensCurrentZen`), après le
dialogue ; pendant le délai il est refusé avant même `guard()`.

### Traductions

8 clés × 5 langues (`zen_exit_title`, `zen_exit_immediate`, `zen_exit_30m`,
`zen_exit_2h`, `zen_exit_at_end`, `zen_exit_locked` avec `%1$s`, `zen_exit_hint`,
`zen_exit_confirm`), **192 → 200 clés**, 0 manquante / 0 en trop. `zen_exit_locked`
garde le même placeholder `%1$s` dans les 5 langues.

### Vérification

`ZenExitPolicyTest` (sentinelle, clamp, expiration, délai nul, paliers), extension de
`ProtectionPrefsTest` et de `ScheduleViewModelTest` (refus même avec code, passage du
délai, nettoyage, défaut appliqué). ~139 → ~148 tests. Puis `assembleDebug` /
`assembleRelease` / `lintDebug` / `testDebugUnitTest`, et essai sur la tablette
SM-X236B : dialogue sur les deux cartes, défaut 30 min, contrôles désactivés,
restauration DND à l'échéance.

### Documentation

Nouveau §17 dans `docs/1.9.0-BETA-BROUILLON.md`. Aucun texte boutique ni fiche Play à
modifier : fonctionnalité de la Beta, **rien n'est envoyé**.

## Ce qui reste au builder

Disposition exacte du dialogue sur tablette en paysage, libellé final des 8 chaînes,
nommage des tests. Tout le reste est fixé ci-dessus.
