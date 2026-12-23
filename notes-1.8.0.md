## 1.8.0 — Android 17, sans watchdog, cinq langues

Version de préparation Play Store : compatibilité complète avec **Android 17 (API 37)** et
**One UI 9.0**, suppression des services permanents et internationalisation étendue.

## Ce qui change

- **Plus de watchdog ni de service permanent.** La protection n'est plus maintenue par un
  processus tournant en continu. La reprise après redémarrage et la restauration du mode sonore
  s'appuient sur `BootReceiver` (`exported="false"`) et sur une alarme exacte `AlarmManager`,
  déclenchée au début et à la fin des plages ainsi qu'à la fin du mode Zen.
- **Écran de pause sur écran verrouillé.** `USE_FULL_SCREEN_INTENT` est utilisé lorsque Android
  l'autorise ; sinon l'écran s'affiche sous forme de notification à ouvrir.
- **Réveil à la volée** via `CallRedirectionService`, sans service d'arrière-plan résident.
- **Bandeau de permissions in-app.** Si les notifications (`POST_NOTIFICATIONS`) ou les
  permissions d'appel (`ANSWER_PHONE_CALLS`) sont désactivées, un bandeau propose un raccourci
  vers les réglages système.
- **Cinq langues** : anglais (`en`, défaut), espagnol (`es`), français (`fr`), chinois simplifié
  (`zh`) et hindi (`hi`).

## Ce qui ne change pas

- Le blocage des appels sortants, les plages horaires, le mode Zen, les trois contacts autorisés
  et le raccrochage à 3 minutes fonctionnent comme avant.
- Le verrouillage par code (`AppLockManager`) et la base Room sont inchangés : aucune migration
  n'est nécessaire depuis la 1.4.0.
- Aucune connexion réseau, aucun compte, aucune analytique.

## Permissions

Les permissions réellement déclarées restent : rôle **Call redirection**,
`ANSWER_PHONE_CALLS`, `ACCESS_NOTIFICATION_POLICY`, `POST_NOTIFICATIONS`, `VIBRATE`,
`SYSTEM_ALERT_WINDOW`, `USE_FULL_SCREEN_INTENT`, `SCHEDULE_EXACT_ALARM`,
`RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` et `FOREGROUND_SERVICE_SPECIAL_USE` (services
`specialUse` courts : écran de pause et minuteur d'appel).

Aucune permission **Device Admin** ni **exemption d'optimisation batterie** n'est déclarée.

## Sous le capot

- `versionCode` 19, `versionName` 1.8.0, `targetSdk` 37, `compileSdk` 37.
- Suppression du watchdog et des services permanents ; ajout de `BootReceiver` et de
  `ProtectionAlarmReceiver`.
- Textes et métadonnées alignés : `PRIVACY_POLICY.md`, `README*.md`, `docs/*`.

## Vérification

SHA-256 de l'APK `InstantPause-1.8.0.apk` :

```
a14c4808f15660304801b853c3850c27900cc8bdf98f01a671377a27434c2b29
```

SHA-256 de l'AAB `app-release.aab` :

```
eb086d71de82846bff8cea9c1100ab45cc6ae7a7c77556d195da53e0e59af53b
```

## Mise à jour

Les installations 1.7.0 passent en 1.8.0 sans perte de données. La signature release est
inchangée. Si une version **debug** est déjà installée, la désinstaller d'abord : la signature
diffère (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).
