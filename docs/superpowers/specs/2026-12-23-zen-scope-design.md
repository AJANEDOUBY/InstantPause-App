# Amendement — portée du Zen (23 décembre 2026)

*Amende `docs/superpowers/specs/2026-12-23-zen-engagement-design.md`. Approche 1
retenue après arbitrage : un indicateur de portée + contrôle aux deux points
d'entrée. **Aucun code avant approbation de ce document.**

## Pourquoi

Retour d'usage sur tablette (09:11) : avec le délai de sortie actif,
« Arrêter le mode Zen » **et** le switch « Appels entrants » sont désactivés.
L'utilisateur veut choisir **ce que le Zen protège** : seulement « je préfère
attendre avant d'appeler », seulement « appels entrants », ou les deux — « mais pas
pour tout ».
Le délai de sortie ne doit verrouiller que la portée choisie.

## Décisions

| Point | Valeur |
|---|---|
| Portée | `OUTGOING` / `INCOMING` / `BOTH`, choisie dans le dialogue au démarrage |
| Présélection du dialogue | **`OUTGOING`** (le cœur du produit, et « pas pour tout ») |
| Clé absente (Zen démarré avant la maj) | **`BOTH`** : compatibilité, l'engagement en cours sur la tablette garde son comportement |
| Échéances | **Une seule** `emergency_until_wall_ms` conservée ; un seul propriétaire DND, une seule alarme de transition |
| Silence DND pendant le Zen | **Suit la portée entrante** : actif pour `INCOMING` / `BOTH`, pas pour `OUTGOING`. Les plages horaires gardent leur DND historique |
| Délai de sortie | Ne verrouille que le(s) contrôle(s) de la portée choisie ; `stopIncomingSilence()` n'efface plus l'échéance quand `OUTGOING` est engagé |

*Appel* : la question laissée ouverte à l'arbitrage (« le silence DND reste-t-il lié
au Zen entier ? ») est tranchée ainsi parce que la carte « Appels entrants » porte
précisément le silence ; un Zen « je préfère attendre avant d'appeler » qui couperait
quand même les sonneries redeviendrait « pour tout ». À corriger si ce n'est pas votre
intention.

## Copie

`zen_outgoing_title` est **modifié** (clé existante, pas de nouvelle clé) dans les
5 langues, et `zen_scope_outgoing` reprend la même idée en libellé court :

| Langue | `zen_outgoing_title` | `zen_scope_outgoing` |
|---|---|---|
| FR | `Mode Zen - je préfère attendre avant d'appeler` | `Attendre avant d'appeler` |
| EN | `Zen mode - I prefer to wait before calling` | `Wait before calling` |
| ES | `Modo Zen - prefiero esperar antes de llamar` | `Esperar antes de llamar` |
| ZH | `Zen 模式 - 我更愿意等一等再打` | `等一等再打` |
| HI | `ज़ेन मोड - कॉल करने से पहले इंतज़ार करना बेहतर है` | `कॉल से पहले इंतज़ार` |

Les 4 clés de portée restent les seules **nouvelles** clés : parité 200 → **204 clés**
par langue (20 entrées de chaînes au total).

## Comportement par portée

| | `OUTGOING` | `INCOMING` | `BOTH` |
|---|---|---|---|
| Appels sortants bloqués | oui | non | oui |
| Appels entrants rejetés (rôle + `READ_CONTACTS`) | non | oui | oui |
| Silence DND pendant le Zen | non | oui | oui |
| « Arrêter le mode Zen » verrouillé par le délai | oui | oui* | oui |
| Switch « Appels entrants » verrouillé | non | oui | oui |

\* « Arrêter le mode Zen » efface l'échéance partagée : il doit rester verrouillé
quelle que soit la portée, sinon il contournerait un engagement `INCOMING`.

Le switch « Appels entrants » en portée `OUTGOING` reste utilisable et ne coupe que
l'option DND, sans toucher à l'échéance Zen.

## Conception

- `domain/protection/ZenScope.kt` : `enum class ZenScope { OUTGOING, INCOMING, BOTH }`
  avec `includesOutgoing()` / `includesIncoming()`, pure et testable.
- `ProtectionPrefs` : `zen_scope` (`stringPreferencesKey`), `Flow<ZenScope>` +
  `getZenScope()` / `setZenScope()`, effacée par `clearEmergency()`. Valeur absente
  ou inconnue → `BOTH`.
- Écriture atomique au démarrage : `setZenActivation(end, exitAfter, scope)` remplace
  les trois `edit` séparés (répond aussi au point « mineur 5 » de la revue).
- `ScheduleViewModel.activateZenMode(durationMs, exitDelayMs, scope)` écrit la
  portée ; expose `zenScope: StateFlow<ZenScope>`.
- `ShouldBlockCallUseCase` : si `activeReason == EMERGENCY_MODE` et que la portée
  n'inclut pas les sortants → `Allow(PROTECTION_INACTIVE)`.
- `IncomingCallPolicy.shouldReject(decision, scope)` : n'accepte le rejet que si la
  portée inclut les entrants (le service lit la portée et la passe).
- `DndController` : pendant un Zen `EMERGENCY_MODE` sans portée entrante, considère
  la protection inactive pour le filtre ; les plages restent inchangées.
- `ScheduleScreen` : le dialogue ajoute « Pendant ce Zen, protéger : » avec 3 radios ;
  `exitLocked` désactive « Arrêter le mode Zen » (toutes portées) et le switch
  « Appels entrants » seulement si la portée inclut les entrants.

## Ce qui ne change pas

Aucune permission, aucun rôle, aucun réseau ; `ZEN_PRESETS`, les paliers et le défaut
30 min du délai, `ZenExitPolicy`, `ProtectionBoundaries`, les alarmes, les numéros
d'urgence et les 3 contacts de confiance (fail-open), `main`, les fichiers non
commités de l'utilisateur, et **rien n'est envoyé en boutique**.

## Traductions et vérification

4 clés × 5 langues (`zen_scope_title`, `zen_scope_outgoing`, `zen_scope_incoming`,
`zen_scope_both`), libellés courts → **200 → 204 clés** par langue (20 entrées au
total), parité maintenue.

Tests : `ZenScopeTest`, extension de `ShouldBlockCallUseCaseTest`,
`IncomingCallPolicyTest`, `DndControllerTest`, `ProtectionPrefsTest` et
`ScheduleViewModelTest`. Puis suite complète, `assembleDebug` / `assembleRelease` /
`lintDebug`, et essai tablette sur les trois portées avec un Zen court et « Tout de
suite » pour ne pas bloquer l'appareil.

## Ce qui reste au builder

Disposition exacte des deux groupes de radios dans le dialogue, formulation finale
des 4 chaînes, nommage des tests.
