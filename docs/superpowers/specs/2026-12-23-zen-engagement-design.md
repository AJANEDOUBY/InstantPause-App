# Zen engagement — délai de sortie (1.9.0 Beta)

*Spec courte, 23 décembre 2026. Approche 1 retenue après arbitrage ; aucune ligne de
code produit avant approbation de ce document.*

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

## Objectifs

- Au démarrage d'un Zen, permettre de choisir un **délai de sortie** : tout de suite
  (défaut), 30 min, 2 h, ou jusqu'à l'échéance du Zen.
- Pendant ce délai, bloquer `cancelZenMode()` **et** tout raccourcissement du Zen,
  y compris après saisie correcte du code. Le code redevient nécessaire une fois le
  délai écoulé (deux portes successives : temps, puis code).
- Laisser **prolonger** le Zen librement : renforcer la protection n'a jamais demandé le code.
- Garder le délai après un redémarrage et après une mort du process.
- Afficher l'heure de sortie possible, pour que l'attente soit lisible et non punitive.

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
  toutes deux `onActivate(durationMs)` et `onCancel`). Une seule échéance, un seul
  propriétaire DND, une seule alarme : **un seul délai de sortie partagé**.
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
`clearEmergency()`. Même DataStore privé, même base de temps que l'échéance Zen.

### Politique pure, testable

`domain/protection/ZenExitPolicy` :

```
isExitLocked(nowMs, exitAfterMs) = exitAfterMs > nowMs
scheduleExitAfter(nowMs, zenEndMs, delayMs) =
    0                       si delayMs == 0
    min(nowMs + delayMs, zenEndMs)   sinon   // « jusqu'à l'échéance » = zenEndMs
```

`delayMs` ∈ {0, 30 min, 2 h, `END_OF_ZEN`}. Le clamp garantit qu'un délai ne dépasse
jamais la fin du Zen.

### ViewModel (porte, pas seulement l'UI)

- `activateZenMode(durationMs, exitDelayMs = 0)` : calcule `end`, écrit
  `emergencyUntil` puis `zen_exit_after_wall_ms`, `syncDnd()`, `rescheduleAlarms()`.
- Pendant `isExitLocked` : refuser le raccourcissement **avant** même d'appeler
  `guard()` ; l'extension reste autorisée.
- `cancelZenMode()` : refuse si verrouillé ; sinon efface échéance **et** délai,
  puis `syncDnd()` / `rescheduleAlarms()`.
- Le verrou est donc effectif quel que soit l'appelant, pas seulement depuis l'écran.

### Ce que voit l'utilisateur

Sélecteur de délai dans `ZenModeCard`, sous les puces de durée (même style `FilterChip`) :

```
Sortie possible après   [Tout de suite] [30 min] [2 h] [À l'échéance]
La désinstallation reste possible.
```

Zen actif et verrouillé, sur **les deux** cartes :

```
Zen jusqu'à 23:47 · Sortie possible à 22:47
[ Arrêter le Zen ]  (désactivé)
```

Le délai choisi vaut aussi quand le Zen est démarré depuis la carte « Appels entrants » :
le lambda `activateZen` est partagé et porte le délai courant.

### Traductions

7 clés × 5 langues (`zen_exit_title`, `zen_exit_immediate`, `zen_exit_30m`,
`zen_exit_2h`, `zen_exit_at_end`, `zen_exit_locked` avec `%1$s`, `zen_exit_hint`),
**192 → 199 clés**, 0 manquante / 0 en trop.

### Vérification

`ZenExitPolicyTest` (clamp, extension vs raccourcissement, expiration, délai nul),
extension de `ProtectionPrefsTest` et de `ScheduleViewModelTest` (refus même avec code,
passage du délai, nettoyage à l'annulation). ~138 → ~144 tests. Puis
`assembleDebug` / `assembleRelease` / `lintDebug` / `testDebugUnitTest`, et essai sur la
tablette SM-X236B avec un Zen court (délai 30 min) pour valider l'affichage des deux
cartes et la restauration DND à l'échéance.

### Documentation

Nouveau §17 dans `docs/1.9.0-BETA-BROUILLON.md`. Aucun texte boutique ni fiche Play à
modifier : fonctionnalité de la Beta, **rien n'est envoyé**.

## Ce qui reste au builder

Disposition exacte de la rangée de puces sur tablette en paysage, libellé final des
7 chaînes, nommage des tests. Tout le reste est fixé ci-dessus.
