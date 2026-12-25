# Instant Pause

**English** · [Español](README.es.md) · [Français](README.fr.md) · [简体中文](README.zh.md) · [हिन्दी](README.hi.md)

> ✅ **Google Play:** Instant Pause is **live on Google Play** since **11 December 2026** —
> release **1.8.0** (versionCode 19), 178 countries:
> **https://play.google.com/store/apps/details?id=com.instantpause.app**. The signed APK
> remains available below.

> **Former name: CoolDown.** Since version **1.4.0**, the application ID is
> `com.instantpause.app`: `com.cooldown.app` and `com.cooldown` were already taken on
> Google Play. Android therefore treats 1.4.0 as a **different app** — data from the old
> version does not carry over. Only internal class names (`CoolDown*`) keep the old name.

> **Wait until tomorrow before calling.**

Instant Pause is an open-source Android app that helps you **resist impulsive calls**.
During the time windows you set, every outgoing call is intercepted and replaced by a
**sensory pause screen**: breathe, calm down, then decide.

Closing the pause screen does not place the call. Calls stay blocked until the protected
window ends; try again afterward. The intercepted call cannot be resumed from that screen.

No emergency blocking, no surveillance, no server: everything stays on your phone.

The interface is available in **English (default), Spanish, French, Simplified Chinese and
Hindi**. Pick the language in the app — **Security tab › App language** (Android 13 and later) — or
from **Settings › Apps › Instant Pause › Language**; otherwise the app follows the phone language.

> **Current versions.** Google Play serves **1.8.0** (`versionCode 19`). The **1.9.2**
> (`versionCode 22`, `1.9.2`) is available on GitHub Releases. It adds the two Zen cards,
> the optional incoming-call filtering and the Zen exit delay and scope described below,
> plus the exact-alarm banner and the corrected battery instruction in all five languages.

---

## Contents

- [The concept](#the-concept)
- [Features](#features)
- [Protection lock](#protection-lock)
- [How it works](#how-it-works)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Installation](#installation)
- [Google Play](#google-play)
- [Build](#build)
- [Tests](#tests)
- [Permissions](#permissions)
- [Known limitations](#known-limitations)
- [Roadmap](#roadmap)
- [Privacy](#privacy)

---

## The concept

Many calls are made in a moment of anger, fatigue or impulsiveness — and regretted ten
minutes later. Instant Pause does not remove the ability to call: it **inserts a conscious
delay** between the urge and the action.

Three mechanisms, all controlled by you:

| Mechanism | Effect |
|---|---|
| **Time windows** | Recurring, per day of the week (e.g. 22:00 → 07:00) |
| **Zen mode** | One-off block from 4 to 12 hours, triggered with a single tap |
| **Whitelist** | Contacts always reachable, even during an active window |

**Emergency numbers** (112, 15, 17, 18, 19…) are **never** blocked.

---

## Features

### 🕐 Protection windows
- Recurring windows on one or more days of the week.
- **Midnight crossing** handled natively (22:00 → 07:00 covers the next morning, taking
  the starting day into account).
- Start bound included, end bound excluded.
- Instant on/off with a switch.

### 🧘 Zen mode
A "Need a pause now?" button enables an immediate protection of **4, 6, 8, 10 or 12
hours**, without creating a permanent window. Shortening or stopping it requires the code;
starting or extending it does not.

### 🔇 Silence during the pause (optional)
Off by default. Once **Do Not Disturb access** is granted in the Security tab, Instant Pause
also mutes **WhatsApp, Signal and Telegram ringtones** while a window or a Zen mode is
active, then restores the previous sound setting when it ends.
- **Emergency calls and alarms are never silenced**: Android always lets them through.
- If you switch Do Not Disturb off by hand during a window, the app does **not** turn it
  back on before the window ends: it respects your decision.
- If the access is revoked, the app says so instead of pretending.

### 📵 Two Zen cards and incoming calls (1.9.0, optional)

The 1.9.0 release splits the Zen screen into **two distinct cards** that share the same expiry,
the same Do Not Disturb owner and the same transition alarm:

| Card | Meaning |
|---|---|
| **Mode Zen — je préfère attendre avant d'appeler** | Blocks your own outgoing calls (the historical behaviour) |
| **Appels entrants — contacts autorisés seulement** | Rejects incoming calls while the Zen deadline is running |

The second card asks for two things, only when you tap it, never at startup:

- the **Call screening** role (`ROLE_CALL_SCREENING`, `BIND_SCREENING_SERVICE`) — Android
  binds `ZenCallScreeningService` during the ring so the app can allow or reject the call;
- **`READ_CONTACTS`** — Android does not submit calls from numbers saved in the address book
  to a screening app without this permission. The lookup runs in memory during the call;
  the address book is never copied, indexed, stored or transmitted.

Both are optional and revocable. Without them the first card and everything else keep working.
Emergency numbers and the three trusted contacts are always let through (fail-open on any
error or doubt), and a rejected incoming call is written to the local block log. Because
Android sets `Do Not Disturb` to `PRIORITY` during Zen, the tile being lit is normal — the
app restores the previous filter at the deadline.

### 🔒 Zen engagement and scope (1.9.0)

Tapping any duration chip opens a dialog with two choices: **when exit becomes possible**
(right away / 30 min / 2 h / until the Zen ends — 30 min preselected) and **what the Zen
protects** (outgoing calls / incoming calls / both — outgoing preselected). During the
chosen delay, stopping or shortening the Zen is refused **even with the code**; the exit
controls for the chosen scope are disabled and the app shows "Exit allowed at HH:mm".
Uninstalling remains possible and is stated as such in the dialog. No new permission,
role or service: this is only a local preference in the app's private DataStore, written
atomically with the Zen deadline. One deadline, one Do Not Disturb owner, one alarm.

### 📇 Trusted circle (whitelist)
A **Contacts** tab lets you designate up to **3 people** whose calls always go through,
even in the middle of a protection window.
- The contact is picked from the Android address book (**+** button): the system picker
  only lends the chosen entry. Up to 1.8.0 the app never requested `READ_CONTACTS`; from
  **1.9.0** the permission is requested **only** if you turn on incoming-call
  filtering (see below), and the address book is queried in memory at call time, never copied
  or stored.
- The `1 / 3` counter stays visible; at 3, the add button disappears.
- Like switching off a window, **adding or removing** a contact requires the code: it is
  an action that changes the protection.
- Comparison is done in **E.164**, so `06 12 34 56 78`, `+33 6 12 34 56 78` and
  `0033612345678` are recognised as the same number (via `libphonenumber`).
- An allowed call is **capped at 3 minutes**: a floating pill shows "Time left" and the
  timer (`2:59 / 3:00`), the notification repeats it, and a vibration warns at 0:30 then
  0:00.
  The countdown starts at **connection** (ringing does not eat into talk time) and, at
  0:00, the call is **automatically hung up** if the `ANSWER_PHONE_CALLS` permission is
  granted. This permission is **optional**: requested during installation, it can be
  refused and granted later from the Security tab. Without it, the 3-minute limit remains
  a visual reminder (pill, notification, vibration).

### 🌬️ Pause screen
When a call is blocked, a full-screen screen appears (even when locked):
- animated breathing circle and **synchronised gentle vibration**;
- a kind message rather than a plain "Call blocked";
- a **Close** button deliberately inactive for a few seconds.

### 🔔 A single alert
When a call is blocked, **one** "Call blocked" notification appears and vibrates once.
It is never repeated: the call is already declined, insisting every 30 seconds achieves
nothing and pushes people to turn off the app's notifications. It disappears with a tap
(pause screen) or a swipe.

### 📜 History
Every decision is logged locally: number, date, status
(`Blocked`, `Allowed (whitelist)`, `Closed by user`).
Entries older than **90 days** are purged automatically.

### 🔒 Protection lock
An **alphanumeric code** (at least 6 characters, at least one letter and one digit) is
**mandatory from the first launch** of the app: impossible to skip, impossible to delete
afterwards. It prevents turning off the protection on impulse. It is only requested for
actions that **weaken** the protection — never to block a call or add a window.
See [Protection lock](#protection-lock).

### 🛡️ Robustness
- **No permanent service**: blocking does not depend on the app staying alive — Telecom restarts
  the app cold on every call. Only one alarm is scheduled, at the start and end of a window,
  to restore the sound when *Silence during the pause* is on.
- **Exact alarms**: if Android denies exact alarms while *Silence during the pause* is on,
  a banner explains it and opens the system setting; until then, the sound may return late.
- **Restart**: protection is re-armed after a reboot or an update.
- **Fail-open**: any error, any timeout or a service death lets the call through. The
  worst case is "the call goes through", never "the call is lost".

---

## Protection lock

The enemy is not an attacker: it is **you**, on a bad day. The lock is therefore designed
to resist impulsiveness, not to protect a secret.

### Mandatory, not optional

On first launch, the app shows a single screen: **choose the code**. As long as it does
not exist, no window, no Telecom role, no setting is accessible. Version 1.1.0 left the
code optional: you could enable protection and then turn it off without ever defining
anything. That is fixed: the code is created cold, before anything else, and it can no
longer be deleted from the app (only a **change**, with the old code, is possible).

The code is created **locked**: even in the seconds after its creation, switching off a
window asks for the code again. No grace period.

### What requires the code

| Action | Code required |
|---|---|
| Switch off an active window | ✅ |
| Delete a window (including an ongoing Zen) | ✅ |
| Change the code | ✅ |
| Block a call, add a window, enable Zen | ❌ |
| View the history | ❌ |

### How it is stored

- **PBKDF2-HMAC-SHA256**, random 16-byte salt, **120,000 iterations**, 256 bits.
- The code is **never** written in plain text: only the salt, the hash and the iteration
  count are kept in DataStore.
- Constant-time comparison (`MessageDigest.isEqual`).
- The "unlocked" state exists **in memory only**: it dies with the process and resets
  after **60 seconds** in the background.

### Progressive delay

Three free attempts, then 30 s, 1 min, 2 min, 4 min… up to **15 minutes** between attempts.
The counter is persisted: killing the app does not reset it; neither does rebooting the
phone.

### Anti-uninstall: removed in 1.7.0

Earlier versions used a **device administrator** (no policy) to slow down an impulsive
uninstall. It was **removed in 1.7.0**: Google Play treats an administrator whose only
effect is to block uninstallation as an abusive use, and the benefit was two extra taps
at best.

Uninstalling the app is now a normal Android action. **No device administrator is
requested, declared or left behind by 1.7.0.** The protection against impulse lives in
the code, not in the installer.

> If you came from 1.6.x and had activated the old administrator, Android may still list
> Instant Pause in *Settings → Security → Device admin apps*. Deactivate it there once:
> 1.7.0 no longer declares it and cannot do it for you.

### What the lock does not do

- It does **not** block launching the app (a deliberate choice: protection must remain
  consultable).
- It does not resist `adb`, safe mode, or clearing the app's data.
- It does not prevent an uninstall: nothing in the app can.
- **Forgotten code = no recovery possible**: you must clear the app's data (which also
  deletes the windows) or uninstall the app.

---

## How it works

Instant Pause uses the **Android Telecom** API `CallRedirectionService`, available since
Android 10 through the system role `ROLE_CALL_REDIRECTION`.

```mermaid
sequenceDiagram
    participant U as User
    participant T as Telecom
    participant S as CallRedirectionService
    participant D as Domain
    participant P as PauseActivity

    U->>T: Outgoing call
    T->>S: onPlaceCall(handle, account, …)
    Note over S: Emergency? → placeCallUnmodified()
    S->>D: ShouldBlockCallUseCase (async, 2 s timeout)
    D-->>S: Allow | Block
    alt Allow
        S->>T: placeCallUnmodified()
    else Block
        S->>T: cancelCall()
        S->>S: log + PauseForegroundService + notification
        S->>P: Pause screen
    end
```

Important design points:

1. **No I/O on the Telecom callback thread** — the decision is computed in a
   `CoroutineScope(SupervisorJob + Dispatchers.IO)`, with a 2 s timeout.
2. **A single response per call** — an `AtomicBoolean` guard per call prevents double
   responses (which would trigger an `IllegalStateException` on the Telecom side).
3. **Explicit fail-open** — every failure is logged, never silent.
4. **Synchronous notification in `decline()`** — Telecom destroys the service right after
   `cancelCall()`; a `launch()` would be cancelled before running.

---

## Architecture

Four layers, with no dependency from the domain to the UI or Android.

Since 1.8.0, **no permanent background service or watchdog runs**. A short-lived `specialUse`
service opens the pause screen, while `BootReceiver` and `AlarmManager` only restore the previous
sound state at boot and at window boundaries.

```
app/src/main/java/com/instantpause/app/
├── CoolDownApplication.kt          # @HiltAndroidApp
├── data/
│   ├── datastore/ProtectionPrefs.kt    # DataStore: Zen, role, banner, code hash
│   ├── local/                          # Room: entities, DAOs, database, converters
│   └── repository/RepositoryImpls.kt   # Implementations + 90-day purge
├── di/                                 # Hilt modules (DataStore, security, hasher, clock)
├── domain/
│   ├── model/Models.kt                 # Schedule, WhitelistEntry, BlockedLog
│   ├── dnd/                            # Optional Do Not Disturb during a window
│   ├── language/                       # App language (LocaleManager) + supported tags
│   ├── pause/PauseMessagePolicy.kt     # User pause sentence: trimming, length cap
│   ├── phone/                          # PhoneNumberAnalyzer (interface) + implementation
│   ├── protection/ProtectionState.kt   # Single source of truth: window or Zen active?
│   ├── repository/Repositories.kt      # Contracts
│   ├── security/                       # PassphrasePolicy, PBKDF2, delays, AppLockManager
│   └── usecase/ShouldBlockCallUseCase.kt  # Core logic: Allow / Block
├── system/
│   ├── CoolDownCallRedirectionService.kt  # Telecom interception
│   ├── PauseForegroundService.kt          # Opens the UI from the background
│   ├── ProtectionAlarmScheduler.kt        # One alarm at window boundaries (sound)
│   ├── ProtectionAlarmReceiver.kt         # Wakes at start/end of a window
│   ├── ProtectionAlertNotifier.kt         # Channels + notifications
│   └── BootReceiver.kt                    # After reboot / update
└── ui/
    ├── main/      # Home, help banner, role activation
    ├── schedule/  # Windows + history (Compose)
    ├── security/  # Lock: code, delays
    ├── pause/     # Sensory pause screen
    ├── logs/      # Detailed log
    └── theme/     # Material 3
```

**Business decision** (`ShouldBlockCallUseCase`):

```
Emergency?              → Allow(EMERGENCY_NUMBER)   // never blocked
No protection active?   → Allow(PROTECTION_INACTIVE)
Whitelisted?            → Allow(WHITELISTED)        // wins over Zen and windows
Otherwise               → Block(EMERGENCY_MODE | SCHEDULE_WINDOW)
Error / timeout         → Allow(FAIL_OPEN)
```

---

## Tech stack

| Category | Choice |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 (BOM 2026.02.01) |
| Dependency injection | Hilt 2.60.1 (KSP) |
| Local database | Room 2.8.5 |
| Preferences | DataStore Preferences 1.2.1 |
| Phone numbers | libphonenumber 9.0.41 |
| Build | AGP 9.4.1 · JDK 17 |
| SDK | `minSdk 29` (Android 10) · `targetSdk 37` |

No network dependency, no analytics, no account.

---

## Installation

### Download

The latest signed APK is in **[Releases](../../releases/latest)**:

**[⬇ InstantPause-1.9.2](../../releases/download/v1.9.2/InstantPause-1.9.2.apk)** - 6.8 MB · Android 10+

The previous version is **[⬇ InstantPause-1.9.1](../../releases/download/v1.9.1/InstantPause-1.9.1.apk)** - Android 10+.
Both use the same package `com.instantpause.app` and the same signing key, so 1.9.2 installs
over 1.8.0, 1.9.0 or 1.9.1 and keeps your data. Debug builds use `com.instantpause.app.debug` and can
live alongside it.

> 1.8.0 is **live on Google Play**. Its signed APK is also attached to the `v1.8.0`
> release and remains the direct download.

Google Play: **https://play.google.com/store/apps/details?id=com.instantpause.app** (1.8.0).

```bash
# Verify the integrity of the downloaded file
sha256sum InstantPause-1.9.2.apk
sha256sum InstantPause-1.9.1.apk
# c52897b6837ad3f0e43b54f7cd828e22758c8ac7f1808c58931edb1a03042627
# 6418a6329d88eff668208588aa92ae5698681c10ebfb5f2ce8ce77d8c7aa695a
```

> 🔄 **Package renamed in 1.4.0**: versions 1.3.x and earlier used
> `com.cooldown.app`. Android cannot switch from one package to another: to install
> 1.4.0, **uninstall the old version first** (by deactivating its device admin from the
> Security tab). Code, windows and allowed contacts must be created again.

> ⚠️ If a **debug** build is already installed, uninstall it first: the signature
> differs, Android will refuse the update (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). The
> debug package is `com.instantpause.app.debug`.

> 🛡️ Some preinstalled antivirus apps (AVG/Avast on itel, Infinix…) show "suspicious
> application" for any APK installed outside the Play Store. It is a heuristic on the
> **source**, not an analysis of the code: do not tap "REMOVE".

### Requirements
- Android **10 (API 29)** or higher.
- The manufacturer must expose the **Call Redirection** role
  (available on almost all devices, not guaranteed on heavily modified forks).

### Steps
1. Install the APK (release or local build).
2. Open the app → **choose your protection code**. It is mandatory: the screen cannot be
   bypassed, and the code can no longer be deleted afterwards.
3. Grant **Pass and manage phone calls** (optional): this is what allows the call to be cut
   at 3 minutes. You can refuse and grant it later from the Security tab — without it, an
   allowed contact could keep you on the phone for an hour.
4. Accept the **Call redirection** role.
5. Allow **full-screen display** (Android 14+): the Android setting opens
   automatically. This step is offered **only once** and is not blocking — without it,
   the pause screen appears as a simple notification to tap.
6. Grant the remaining permissions:
   - **Notifications** (Android 13+) — for the block alert;
   - **Display over other apps** — for the pause screen.
7. Create a time window (or enable Zen mode) and test with a neutral number.

---

## Google Play

Instant Pause is **live on Google Play** since **11 December 2026**, with release 1.8.0
(versionCode 19) in **178 countries**:
**https://play.google.com/store/apps/details?id=com.instantpause.app**. The application is
published under the identifier **`com.instantpause.app`** — immutable once the app is
created in the Play Console.

| Item | Value |
|---|---|
| Identifier | `com.instantpause.app` (debug: `com.instantpause.app.debug`) |
| Format to upload | **`.aab`** (`gradlew :app:bundleRelease`) |
| Target | `targetSdk 37`, `minSdk 29` |
| Signing | release keystore; Play App Signing then manages the distribution key |
| Data collection | **none** (see [Privacy](#privacy)) |
| Privacy policy | **https://ajanedouby.github.io/instant-pause-privacy/** |

The Play Console required the following for the first publication (all completed):

1. a public **privacy policy URL** — done:
   **https://ajanedouby.github.io/instant-pause-privacy/** (GitHub Pages of the public
   repository [`instant-pause-privacy`](https://github.com/AJANEDOUBY/instant-pause-privacy),
   generated from [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) and also served as
   [Markdown](https://ajanedouby.github.io/instant-pause-privacy/PRIVACY_POLICY.md));
2. the **Data safety** form — here everything is local: "no data collected";
3. the **justification for sensitive permissions**, to be written when submitting:
   - `ANSWER_PHONE_CALLS` (optional): hang up at 3 minutes a call to an allowed contact;
   - `specialUse` foreground service: briefly showing the pause screen and the call timer;
   - `USE_FULL_SCREEN_INTENT`: show the pause screen over the lock screen;
   - `READ_CONTACTS` (since 1.9.0): to declare before the next Play release — see
     [`docs/PERMISSIONS-PLAY.md`](docs/PERMISSIONS-PLAY.md);
4. the **foreground services** usage declaration (separate form).

> ⚠️ Play review is the friction point, not the code: `ANSWER_PHONE_CALLS` is one of the
> most scrutinised permissions. The GitHub repository remains the distribution channel
> for signed APKs, independently of the Store.

---

## Build

```bash
# Clone
git clone https://github.com/AJANEDOUBY/InstantPause-App.git
cd InstantPause-App

# Debug APK
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Unit tests
./gradlew :app:testDebugUnitTest
```

On Windows: `gradlew.bat`.

The `local.properties` file (SDK path) is not versioned — Android Studio generates it
automatically, or set `sdk.dir=/path/to/Android/Sdk`.

### Publishing a release

The `release.ps1` script chains everything: tests, release build (R8), signing,
verification, git tag and GitHub publication with the APK as an asset.

```powershell
# Full dry run, without tag or publication
.\release.ps1 -DryRun

# With custom release notes
.\release.ps1 -Notes .\notes-1.8.0.md
```

If the signing credentials are set (see below), Gradle produces a signed APK directly:
the script verifies it instead of re-signing it. Otherwise, it produces an unsigned APK,
which the script zipaligns and signs itself with the keystore.

For a Google Play upload, also produce the bundle:

```bash
./gradlew :app:bundleRelease
# → app/build/outputs/bundle/release/app-release.aab
```

### Signing: no secrets in the repository

`app/build.gradle.kts` contains **no** password: it is versioned. Signing credentials are
read from `local.properties` (ignored by git) or, failing that, from environment variables
— handy for CI.

```properties
# local.properties — never commit (already in .gitignore)
signing.storeFile=keystore/cooldown-release.jks
signing.storePassword=…
signing.keyAlias=cooldown
signing.keyPassword=…
```

Equivalent variables: `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
`SIGNING_KEY_PASSWORD`.

Without these values (or without a keystore), the build **does not break**:
`assembleRelease` produces an unsigned APK, and `release.ps1` signs it with
`keystore/cooldown-release.jks`.

> ✅ The password appeared in plain text in `app/build.gradle.kts` until commit
> `2fe34c4`. It was **rotated** on 7 November 2026, and the public history was
> **rewritten** with `git filter-repo` on 8 November 2026. The old value is dead: it no
> longer opens the keystore, and Play App Signing was not affected. See
> `docs/KEYSTORE.md` for the procedure and the remaining GitHub cache caveat.

Requirements:

- a **keystore** in `keystore/cooldown-release.jks` (see `.gitignore`: this file must
  **never** be committed);
- a **GitHub token** in `$env:GITHUB_TOKEN`, or credentials registered with the git
  credential manager (`git credential approve`).

The tag created is `v<versionName>`; `versionName`/`versionCode` must be incremented in
`app/build.gradle.kts` before each release.

---

## Tests

174 unit tests cover the business logic, with no Android dependency at runtime:

| Suite | Coverage |
|---|---|
| `ScheduleTest` (11) | windows, included/excluded bounds, days, midnight crossing |
| `ScheduleViewModelTest` (7) | Zen mode creates no window, duration clamped, shortening needs the code |
| `ShouldBlockCallUseCaseTest` (8) | emergency, Zen mode, window, whitelist, expiry, default region |
| `EmergencyNumberMatcherTest` (6) | 112/15/17/18/19, separators, normal numbers, region fallback |
| `DndControllerTest` (12) | previous filter saved, manual cut-off not reapplied, restore at the end |
| `PauseMessagePolicyTest` (4) | blank input, trimming, length cap, ordinary sentence kept |
| `ProtectionPrefsTest` (3) | stored pause message, normalisation, clearing returns the default |
| `BlockStatusConvertersTest` (2) | Room ↔ `BlockStatus` mapping, unknown value |
| `PassphrasePolicyTest` (7) | length, letter + digit, normalisation, accents |
| `PassphraseHasherTest` (7) | determinism, salt, correct/wrong code, corrupted hash |
| `LockoutPolicyTest` (4) | free attempts, doubling, 15 min ceiling, counter |
| `AppLockManagerTest` (20) | lifecycle, code created locked, restart, persisted delay, 60 s relock, change/removal, storage failure |
| `CallTimerTextTest` (3) | `2:59 / 3:00` format, two-digit seconds, Latin digits whatever the locale |
| `LanguageTagsTest` (5) | `fr-FR`/`es-419`/`FR`, unsupported language falls back to the phone |
| `OnboardingStageTest` (11) | step order: code → hang-up → role → full screen → app |
| `ExactAlarmNoticeTest` (4) | exact-alarm banner: API 31+, DND on, permission missing, hidden otherwise |
| `ExampleUnitTest` (1) | sanity check of the test runner |

That is **174 tests** in total (the table above lists the historical suites; the 1.8.0/1.9.0
additions cover DND boundaries, the call-screening policy, the Zen exit delay, the Zen
scope and emergency matching, 1.9.1 adds the exact-alarm banner and 1.9.2 fixes the battery
instruction).

```bash
./gradlew :app:testDebugUnitTest
# → app/build/reports/tests/testDebugUnitTest/index.html
```

The use case depends on the `PhoneNumberAnalyzer` interface (not on the Android
implementation), which allows it to run with in-memory fakes.

> Scenarios involving Telecom (real interception, foreground services, notifications)
> must be validated on a **physical device**: the emulator does not always expose the
> `ROLE_CALL_REDIRECTION` role.

---

## Permissions

| Permission | Reason |
|---|---|
| `BIND_CALL_REDIRECTION_SERVICE` | Access to the Telecom flow (granted through the system role, not by the user) |
| `BIND_SCREENING_SERVICE` *(1.9.0)* | Call screening role: allow or reject an incoming call while Zen is active |
| `READ_CONTACTS` *(1.9.0, optional)* | Let Android submit calls from saved contacts to the screening service — in-memory lookup at call time only |
| `POST_NOTIFICATIONS` | Single block alert |
| `VIBRATE` | Haptic feedback on the pause screen |
| `SYSTEM_ALERT_WINDOW` | Show the pause screen above the dialer |
| `USE_FULL_SCREEN_INTENT` | Display on the lock screen — offered once at install on Android 14+ (non-blocking) |
| `RECEIVE_BOOT_COMPLETED` | Re-arming after reboot |
| `SCHEDULE_EXACT_ALARM` | Wake at the start/end of a window to restore the sound (only if *Silence during the pause* is on; the in-app banner opens the exact alarm setting, inexact fallback if still denied) |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Pause screen and call timer (short-lived, no permanent service) |
| `ANSWER_PHONE_CALLS` | Hang up at 3:00 a call to an allowed contact — optional, can be granted later from the Security tab |
| `ACCESS_NOTIFICATION_POLICY` | Optional: turns on Do Not Disturb during a window (granted in the Security tab, off by default) |

---

## Known limitations

- **VoIP calls not covered** (WhatsApp, Signal, Messenger, Telegram) — *next project,
  outside the scope of 1.8.x*. These apps do not place calls through Telecom: they open
  their own audio stream, and `CallScreeningService` is never consulted. No Android API
  allows a third-party app to see or reject a VoIP call. Concretely, during a protected
  window:
  - a WhatsApp or Signal call goes through **normally**;
  - Instant Pause does not see it, does not show it in the history and does not display
    the pause screen;
  - only **classic phone calls** are covered.

  The only realistic lead is an **accessibility service** that detects the opening of the
  call window and overlays the pause screen. Three reasons not to have done it:
  1. blocking would be **partial and late**: a screen can be interposed before connection,
     but an already established call cannot be cancelled;
  2. the "Accessibility" permission grants reading of **everything** displayed, messages
     included; for an app that sells peace of mind, this trade-off must be chosen
     explicitly by the user, not inherited from an update;
  3. detection depends on the wording and UI structure of each app: it breaks with every
     WhatsApp or Signal redesign.

  In the meantime, the scope is assumed and displayed as such: **app calls are not
  blocked**. See the [roadmap](#roadmap).
- **Emergency numbers**: deliberately out of scope, and **not testable** in development.
- **Hang-up at 3:00 conditional on `ANSWER_PHONE_CALLS` (optional)**:
  `TelecomManager.endCall()`, the only API that lets a third-party app cut a line,
  requires this permission. If refused or revoked, the call is not cut: the 3-minute limit
  remains a visual reminder (pill, notification, vibration). Once granted, the call is cut
  cleanly at the end of the timer. The pill disappears by itself on hang-up; if the call
  never connected (busy, not answered), it may remain until the 3-minute deadline.
- **Revocable role**: if the system removes `ROLE_CALL_REDIRECTION` (another filtering
  app, an update), protection stops; the app detects it and shows a banner.
- **Bypassable lock**: the code protects the app's settings, not the system. `adb`,
  clearing data, safe mode or uninstalling the app from Settings remain possible. See
  [Protection lock](#protection-lock).
- **Interactive response**: one-tap authorisation (Telecom's `allowInteractiveResponse`)
  is not yet implemented — blocking is binary.
- **Manufacturer fork**: very aggressive overlays (battery management, autostart) can
  **delay `BOOT_COMPLETED`** to the point of never delivering it. On these devices
  (itel/Transsion, Xiaomi, Infinix…), allow Instant Pause in **Autostart** and
  **no battery restrictions**. The app shows an amber banner as long as the energy exemption
  is missing. Call interception, however, **keeps working**: Telecom restarts the process cold
  on every call.

---

## Roadmap

- [ ] Interactive response via `redirectCall()` (allow the call from the pause screen)
- [ ] VoIP call blocking: overlay via accessibility service when
      WhatsApp/Signal/Telegram opens during a protected window (code or breathing to
      enter). **Postponed** — see [Known limitations](#known-limitations) for the
      trade-offs to settle before writing code.
- [ ] Default windows offered on first launch
- [ ] Contact import for the whitelist
- [ ] Statistics (calls avoided per week)
- [ ] Widget / quick settings tile for Zen mode
- [ ] Instrumented tests (PauseActivity, foreground services)

---

## Privacy

The full policy is in [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) and published online at
**https://ajanedouby.github.io/instant-pause-privacy/**.

- **No network connection.** The app contains neither an HTTP client nor an advertising
  SDK.
- **No account, no identifier.**
- Windows, whitelist and history stay in the application's private storage
  (Room + DataStore).
- `android:allowBackup="false"`: no automatic cloud backup of data.
- Instant Pause's call history is **separate** from the system call log.

---

## Disclaimer

Instant Pause is a self-discipline tool, not a medical device or parental control.
It does not replace professional support if your difficulties are related to your health.

Always test the application with a **neutral number** before relying on it daily.
