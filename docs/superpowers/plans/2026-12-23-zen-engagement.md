# Zen engagement Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ajouter à la 1.9.0 Beta un délai de sortie du mode Zen, choisi dans un dialogue à l'appui sur une durée, qui bloque toute sortie ou raccourcissement pendant ce délai.

**Architecture:** Une politique pure `ZenExitPolicy` calcule une échéance absolue murale, stockée dans `ProtectionPrefs` aux côtés de `emergency_until_wall_ms`. `ScheduleViewModel` fait office de porte (refus même avec le code) et expose l'état ; `ScheduleScreen` ouvre le dialogue, affiche l'heure de sortie et désactive les commandes de sortie. `DndController`, les alarmes et les rôles Telecom ne changent pas.

**Tech Stack:** Kotlin 2.2.10 · Jetpack Compose Material 3 · Hilt · DataStore Preferences · JUnit4 + kotlinx-coroutines-test · `gradlew.bat` / JBR 25 · `adb` pour la vérification tablette.

**Spec:** `docs/superpowers/specs/2026-12-23-zen-engagement-design.md`

## Global Constraints

- `versionCode = 20`, `versionName = "1.9.0-beta"`, suffixe debug `-debug` ; `minSdk 29`, `targetSdk 37`.
- Aucune permission, aucun rôle, aucun administrateur d'appareil, aucun service, aucun réseau (`INTERNET` absent).
- `ZEN_PRESETS` inchangé : 4 h / 6 h / 8 h / 10 h / 12 h ; `MIN_ZEN_MS = 5 min`, `MAX_ZEN_MS = 24 h`.
- Paliers : `0`, `30 min`, `2 h`, `END_OF_ZEN` ; défaut `30 min` ; dialogue à l'appui sur une puce, sur les deux cartes.
- Base de temps murale, identique à `emergency_until_wall_ms` ; pas de `elapsedRealtime`.
- Fail-open inchangé : numéros d'urgence et 3 contacts de confiance passent toujours.
- Parité des 5 langues : mêmes clés, mêmes placeholders (`%1$s` dans `zen_exit_locked`), libellés courts ; **192 → 200 clés**.
- Aucune fiche boutique, aucun APK, aucun tag, aucune publication ; `main` intact (`e2d8d13`).
- `app/src/main/AndroidManifest.xml` (2 `tools:ignore` non commités) et `docs/note-immobilier-jadida.md` : ne pas toucher, ne pas committer.
- Style du dépôt : commentaires KDoc en français, noms de tests en français entre backticks, commits `type(scope): message`.

## Review Focus

1. Zen expiré naturellement mais `zen_exit_after_wall_ms` encore en mémoire → `isExitLocked` doit être faux, la sortie redevient libre. *Test ajouté en Tâche 1 : `une echeance de sortie depassee ne verrouille plus`.*
2. Délai « Jusqu'à l'échéance » demandé sur un Zen déjà plus court que le délai → clampé à `zenEndMs`, jamais au-delà. *Test ajouté en Tâche 1 : `le delai jusqu'a l'echeance est clampé sur la fin du Zen`.*
3. Redémarrage pendant le délai → préférence relue depuis le DataStore, verrou maintenu. *Test ajouté en Tâche 2 : `l'echeance de sortie survit a une relecture du DataStore`.*
4. Nouveau Zen démarré pendant un délai en cours (prolongation) → autorisé, délai recalculé, aucun raccourcissement. *Test ajouté en Tâche 3 : `prolonger un Zen verrouille est autorise`.*
5. Dialogue annulé → aucun état écrit, Zen existant inchangé. *Vérification Tâche 5 : étape « dump UI après Annuler » qui contrôle l'absence de changement de `emergency_until_wall_ms`.*

---

### Task 1: `ZenExitPolicy` (politique pure)

**Files:**
- Create: `app/src/main/java/com/instantpause/app/domain/protection/ZenExitPolicy.kt`
- Test: `app/src/test/java/com/instantpause/app/domain/protection/ZenExitPolicyTest.kt`

**Interfaces:**
- Consumes: rien (voisin de `ProtectionBoundaries.kt`).
- Produces: `object ZenExitPolicy` avec `const val END_OF_ZEN: Long = -1L`, `const val DEFAULT_DELAY_MS: Long = 30 * 60 * 1000L`, `val TIERS: List<Long>` = `[0L, DEFAULT_DELAY_MS, 2 * 60 * 60 * 1000L, END_OF_ZEN]`, `fun isExitLocked(nowMs: Long, exitAfterMs: Long): Boolean`, `fun scheduleExitAfter(nowMs: Long, zenEndMs: Long, delayMs: Long): Long`.

- [ ] **Step 1: Write the failing test** — 4 tests : `les paliers et le defaut sont ceux de la spec`, `une echeance de sortie depassee ne verrouille plus`, `le delai jusqu'a l'echeance est clampé sur la fin du Zen`, `un delai nul ne cree aucun verrou`. Assertions avec valeurs exactes : `assertEquals(30 * 60 * 1000L, ZenExitPolicy.DEFAULT_DELAY_MS)` ; `assertFalse(ZenExitPolicy.isExitLocked(2_000L, 1_000L))` ; `assertEquals(zenEnd, ZenExitPolicy.scheduleExitAfter(now, zenEnd, ZenExitPolicy.END_OF_ZEN))` ; `assertEquals(0L, ZenExitPolicy.scheduleExitAfter(now, zenEnd, 0L))`.
- [ ] **Step 2: Run test to verify it fails** — `.\gradlew.bat :app:testDebugUnitTest --tests '*ZenExitPolicyTest*' --console=plain`. Expected: FAIL `Unresolved reference 'ZenExitPolicy'`.
- [ ] **Step 3: Implement `ZenExitPolicy`** — `scheduleExitAfter` = `0L` si `delayMs == 0L`, `zenEndMs` si `delayMs == END_OF_ZEN`, sinon `minOf(nowMs + delayMs, zenEndMs)` ; `isExitLocked` = `exitAfterMs > nowMs`.
- [ ] **Step 4: Run test to verify it passes** — même commande. Expected: BUILD SUCCESSFUL, 4 tests PASS.
- [ ] **Step 5: Commit** — `git add app/src/main/java/com/instantpause/app/domain/protection/ZenExitPolicy.kt app/src/test/java/com/instantpause/app/domain/protection/ZenExitPolicyTest.kt` puis `git commit -m "feat(1.9.0-beta): politique pure du delai de sortie Zen"`.

### Task 2: Préférence `zen_exit_after_wall_ms`

**Files:**
- Modify: `app/src/main/java/com/instantpause/app/data/datastore/ProtectionPrefs.kt`
- Test: `app/src/test/java/com/instantpause/app/data/datastore/ProtectionPrefsTest.kt`

**Interfaces:**
- Consumes: `ZenExitPolicy` (Tâche 1) pour la sentinelle, pas pour le stockage.
- Produces: `val zenExitAfter: Flow<Long>` (défaut `0L`, `distinctUntilChanged()`), `suspend fun getZenExitAfter(): Long`, `suspend fun setZenExitAfter(v: Long)` ; `clearEmergency()` supprime aussi la clé `zen_exit_after_wall_ms`.

- [ ] **Step 1: Write the failing test** — `l'echeance de sortie survit a une relecture du DataStore` : `prefs.setZenExitAfter(1_700_000_000_000L)` puis `assertEquals(1_700_000_000_000L, prefs.getZenExitAfter())` ; et `clearEmergency efface aussi l'echeance de sortie` : écrire `emergencyUntil` + `zenExitAfter`, appeler `clearEmergency()`, assert `0L` sur les deux.
- [ ] **Step 2: Run test to verify it fails** — `.\gradlew.bat :app:testDebugUnitTest --tests '*ProtectionPrefsTest*' --console=plain`. Expected: FAIL `Unresolved reference 'setZenExitAfter'`.
- [ ] **Step 3: Implement dans `ProtectionPrefs`** — clé `longPreferencesKey("zen_exit_after_wall_ms")` dans le `companion object`, section « Délai de sortie Zen » calquée sur la section « Mode Urgence Émotionnelle », `it.remove(ZEN_EXIT_AFTER)` dans `clearEmergency()`.
- [ ] **Step 4: Run test to verify it passes** — même commande. Expected: PASS, aucun autre test rouge.
- [ ] **Step 5: Commit** — `git commit -m "feat(1.9.0-beta): persister l'echeance de sortie Zen"`.

### Task 3: Porte dans `ScheduleViewModel`

**Files:**
- Modify: `app/src/main/java/com/instantpause/app/ui/schedule/ScheduleViewModel.kt`
- Test: `app/src/test/java/com/instantpause/app/ui/schedule/ScheduleViewModelTest.kt`

**Interfaces:**
- Consumes: `ZenExitPolicy` (Tâche 1), `ProtectionPrefs.getZenExitAfter()` / `setZenExitAfter()` (Tâche 2).
- Produces: `val zenExitAfter: StateFlow<Long>` (`stateIn` sur `viewModelScope`, `SharingStarted.WhileSubscribed(5_000)`, `initialValue = 0L`) ; `fun activateZenMode(durationMs: Long = ZEN_DURATION_MS, exitDelayMs: Long = ZenExitPolicy.DEFAULT_DELAY_MS)` ; `cancelZenMode()` et `stopIncomingSilence()` refusent si verrouillé.

- [ ] **Step 1: Write the failing tests** — 4 tests : `le delai par defaut est applique au demarrage du Zen` (après `activateZenMode()`, `getZenExitAfter()` ≈ `now + 30 min`, `> now`), `annuler le Zen pendant le delai est refuse` (`emergencyUntil` inchangé), `eteindre la carte entrante pendant le delai est refuse` (`emergencyUntil` et `dnd_enabled` inchangés), `prolonger un Zen verrouille est autorise` (`activateZenMode(12h)` allonge l'échéance). Utiliser `prefs.setZenExitAfter(...)` pour armer le verrou.
- [ ] **Step 2: Run test to verify it fails** — `.\gradlew.bat :app:testDebugUnitTest --tests '*ScheduleViewModelTest*' --console=plain`. Expected: FAIL sur les assertions de refus / `Unresolved reference 'zenExitAfter'`.
- [ ] **Step 3: Implement dans `ScheduleViewModel`** — `zenExitAfter` ; dans `activateZenMode`, calculer `end`, lire `currentUntil` et `getZenExitAfter()`, refuser si `ZenExitPolicy.isExitLocked(now, exitAfter) && end < currentUntil`, puis `prefs.setEmergencyUntil(end)` et `prefs.setZenExitAfter(ZenExitPolicy.scheduleExitAfter(now, end, exitDelayMs))` avant `syncDnd()` / `rescheduleAlarms()` ; garde `if (ZenExitPolicy.isExitLocked(System.currentTimeMillis(), prefs.getZenExitAfter())) return` au début des coroutines de `cancelZenMode()` et `stopIncomingSilence()`.
- [ ] **Step 4: Run test to verify it passes** — `:app:testDebugUnitTest` complet (la suite, pas seulement ce fichier). Expected: BUILD SUCCESSFUL, 143 tests.
- [ ] **Step 5: Commit** — `git commit -m "feat(1.9.0-beta): verrouiller la sortie du Zen dans le ViewModel"`.

### Task 4: Chaînes (8 clés × 5 langues)

**Files:**
- Modify: `app/src/main/res/values/strings.xml`, `values-fr`, `values-es`, `values-zh`, `values-hi`

**Interfaces:**
- Consumes: rien.
- Produces: `zen_exit_title`, `zen_exit_immediate`, `zen_exit_30m`, `zen_exit_2h`, `zen_exit_at_end`, `zen_exit_locked` (avec `%1$s`), `zen_exit_hint`, `zen_exit_confirm`.

*Ressources = configuration : pas de test JUnit ; le contrôle est le script de parité + lint.*

- [ ] **Step 1: Add the 8 keys to each of the 5 files** — libellés courts ; FR `Sortie possible après` / `Tout de suite` / `30 min` / `2 h` / `Jusqu'à l'échéance` / `Sortie possible à %1$s` / `La désinstallation reste possible.` / `Démarrer`. EN/ES/ZH/HI équivalents, **même placeholder `%1$s`** dans `zen_exit_locked`.
- [ ] **Step 2: Verify parity** — script PowerShell comptant `<string name=` dans les 5 dossiers et comparant les clés à `values/`. Expected: `200` partout, 0 manquante, 0 en trop ; `zen_exit_locked` contient `%1$s` dans les 5 fichiers.
- [ ] **Step 3: Verify lint** — `.\gradlew.bat :app:lintDebug --console=plain`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 4: Commit** — `git commit -m "feat(1.9.0-beta): 8 chaines du delai de sortie Zen en 5 langues"`.

### Task 5: Dialogue et état verrouillé dans `ScheduleScreen`

**Files:**
- Modify: `app/src/main/java/com/instantpause/app/ui/schedule/ScheduleScreen.kt`

**Interfaces:**
- Consumes: `viewModel.zenExitAfter`, `ZenExitPolicy.isExitLocked`, `ScheduleViewModel.activateZenMode(durationMs, exitDelayMs)`, les 8 clés de la Tâche 4.
- Produces: `ZenExitDelayDialog(durationMs: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit)` (privé, `@Composable`) ; `activateZen: (Long) -> Unit` ouvre le dialogue ; `exitLocked: Boolean` et `exitAtLabel: String` calculés dans `ScheduleScreen`.

*Le dépôt n'a pas de test unitaire Compose : la porte de vérification est le build + le dump UI tablette.*

- [ ] **Step 1: Implement `ZenExitDelayDialog`** — `AlertDialog`, titre `zen_exit_title`, 4 `RadioButton` + libellés (`0L`, `30 min`, `2 h`, `END_OF_ZEN`), `zen_exit_hint`, boutons `action_cancel` et `zen_exit_confirm` ; état `selected` initialisé à `ZenExitPolicy.DEFAULT_DELAY_MS`.
- [ ] **Step 2: Wire `activateZen`** — état `pendingZenDuration: Long?` ; sur puce, conserver la logique `shortensCurrentZen` → `guard(...)` puis ouvrir le dialogue, sinon ouvrir directement ; `onConfirm` appelle `viewModel.activateZenMode(durationMs, delayMs)` et ferme le dialogue.
- [ ] **Step 3: Afficher et désactiver** — calculer `exitLocked = ZenExitPolicy.isExitLocked(nowMs, zenExitAfter)` et `exitAtLabel = stringResource(R.string.zen_exit_locked, formatClock(zenExitAfter))` ; passer `exitLocked` / `exitAtLabel` aux deux cartes ; désactiver « Arrêter le mode Zen » de `ZenModeCard` et le switch de `IncomingSilenceCard` quand verrouillé, afficher `exitAtLabel` sur les deux.
- [ ] **Step 4: Run build** — `.\gradlew.bat :app:assembleDebug :app:lintDebug --console=plain`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 5: Verify on tablet** — `adb -s R5GL350ZJ9P install -r app/build/outputs/apk/debug/app-debug.apk`, restaurer les 2 rôles (`cmd role add-role-holder ...`) et `pm grant ... READ_CONTACTS`, lancer `MainActivity`. `uiautomator dump` : appui sur une puce affiche le dialogue avec `30 min` présélectionné ; `Annuler` ne change pas `emergency_until_wall_ms` ; démarrer un Zen affiche `Sortie possible à …` sur les deux cartes et les commandes de sortie désactivées.
- [ ] **Step 6: Commit** — `git commit -m "feat(1.9.0-beta): dialogue du delai de sortie et controles verrouilles"`.

### Task 6: Documentation et vérification finale

**Files:**
- Modify: `docs/1.9.0-BETA-BROUILLON.md`
- Test: aucun (documentation)

**Interfaces:**
- Consumes: les 5 tâches précédentes.

- [ ] **Step 1: Add §17** — décisions d'arbitrage (paliers, défaut 30 min, dialogue), fichiers touchés, 200 clés, ~148 tests, état « rien n'est envoyé ».
- [ ] **Step 2: Run full verification** — `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug :app:assembleRelease --console=plain`. Expected: BUILD SUCCESSFUL ; compter les `TEST-*.xml` → ~148 tests, 0 échec ; parité 200 clés ; `git status --short` ne montre que `app/src/main/AndroidManifest.xml` (travail utilisateur) et `docs/note-immobilier-jadida.md`.
- [ ] **Step 3: Commit** — `git commit -m "docs(1.9.0-beta): bilan du delai de sortie Zen"`.

---

## Self-Review

- **Spec coverage** : intention, arbitrage, objectifs, anti-objectifs, contraintes, état, politique, ViewModel, UI, 8 traductions, vérification, §17 → couverts par les tâches 1 à 6.
- **Step scan** : chaque étape porte une commande, une signature ou un test nommé ; aucune étape « TBD ».
- **Type consistency** : `zenExitAfter` (Flow dans `ProtectionPrefs`, StateFlow dans le ViewModel), `ZenExitPolicy.DEFAULT_DELAY_MS`, `END_OF_ZEN`, `scheduleExitAfter` et `isExitLocked` gardent les mêmes noms et types de la Tâche 1 à la Tâche 5.
- **Review Focus** : les 5 entrées renvoient chacune à un test ou une vérification dans la tâche propriétaire, ajoutés ci-dessus.
- **Proportion** : le plan tient dans le même ordre de grandeur que la spec ; les corps de code restent des signatures et des assertions.
