# Instant Pause

[English](README.md) · [Español](README.es.md) · **Français** · [简体中文](README.zh.md) · [हिन्दी](README.hi.md)

> ✅ **Google Play :** Instant Pause est **disponible sur Google Play** depuis le
> **11 décembre 2026** — version **1.8.0** (versionCode 19), 178 pays :
> **https://play.google.com/store/apps/details?id=com.instantpause.app**. L'APK signé
> reste disponible ci-dessous.

> **Ancien nom : CoolDown.** Depuis la version **1.4.0**, l'identifiant de l'application est
> `com.instantpause.app` : `com.cooldown.app` et `com.cooldown` étaient déjà réservés sur
> Google Play. Android considère donc la 1.4.0 comme une **application différente** — les
> données de l'ancienne version ne suivent pas. Seuls les noms de classes internes
> (`CoolDown*`) gardent l'ancienne appellation.

> **Attendez demain avant d'appeler.**

Instant Pause est une application Android open source qui vous aide à **résister aux appels impulsifs**.
Pendant les plages horaires que vous définissez, chaque appel sortant est intercepté et remplacé par
un **écran de pause sensoriel** : respirer, se calmer, puis décider.

Fermer l’écran de pause ne passe pas l’appel. Les appels restent bloqués jusqu’à la fin de la
plage protégée : réessayez après. L’appel intercepté ne peut pas être repris depuis cet écran.

Pas de blocage d'urgence, pas de surveillance, pas de serveur : tout reste sur votre téléphone.

L'interface est disponible en **anglais (par défaut), espagnol, français, chinois simplifié et
hindi**. La langue se choisit dans l'app — **onglet Sécurité › Langue de l'application**
(Android 13 et plus) — ou dans **Réglages › Applications › Instant Pause › Langue** ; sinon
l'app suit la langue du téléphone.

> **Versions en cours.** Google Play diffuse la **1.8.0** (`versionCode 19`). La **1.9.2**
> (`versionCode 22`, `1.9.2`) est disponible sur GitHub Releases. Elle apporte les deux
> cartes Zen, le filtrage facultatif des appels entrants, le délai et la portée du Zen
> décrits plus bas, le bandeau d'alarmes exactes et la consigne batterie corrigée dans les
> cinq langues.

---

## Sommaire

- [Le concept](#le-concept)
- [Fonctionnalités](#fonctionnalités)
- [Verrou de protection](#verrou-de-protection)
- [Comment ça marche](#comment-ça-marche)
- [Architecture](#architecture)
- [Stack technique](#stack-technique)
- [Installation](#installation)
- [Google Play](#google-play)
- [Compilation](#compilation)
- [Tests](#tests)
- [Permissions](#permissions)
- [Limites connues](#limites-connues)
- [Feuille de route](#feuille-de-route)
- [Confidentialité](#confidentialité)

---

## Le concept

Beaucoup d'appels sont passés dans un moment de colère, de fatigue ou d'impulsivité — et regrettés
dix minutes plus tard. Instant Pause ne supprime pas la possibilité d'appeler : il **insère un délai
conscient** entre l'envie et l'action.

Trois mécanismes, tous contrôlés par vous :

| Mécanisme | Effet |
|---|---|
| **Plages horaires** | Récurrentes, par jour de la semaine (ex. 22:00 → 07:00) |
| **Mode Zen** | Blocage ponctuel de 4 à 12 heures, déclenché en un tap |
| **Whitelist** | Contacts toujours joignables, même pendant une plage active |

Les **numéros d'urgence** (112, 15, 17, 18, 19…) ne sont **jamais** bloqués.

---

## Fonctionnalités

### 🕐 Plages de protection
- Plages récurrentes sur un ou plusieurs jours de la semaine.
- **Franchissement de minuit** géré nativement (22:00 → 07:00 couvre bien le lendemain matin,
  en tenant compte du jour de départ).
- Borne de début incluse, borne de fin exclue.
- Activation / désactivation instantanée par un interrupteur.

### 🧘 Mode Zen
Un bouton « Besoin d'une pause maintenant ? » active une protection immédiate de **4, 6, 8,
10 ou 12 heures**, sans créer de plage permanente. La raccourcir ou l'arrêter exige le code ;
la démarrer ou la prolonger est libre.

### 🔇 Silence pendant la pause (optionnel)
Désactivé par défaut. Une fois l'**accès au mode Ne pas déranger** accordé dans l'onglet
Sécurité, Instant Pause coupe aussi les **sonneries WhatsApp, Signal et Telegram** pendant
une plage ou un mode Zen, puis rétablit le réglage sonore précédent à la fin.
- **Les appels d'urgence et les alarmes ne sont jamais réduits au silence** : Android les
  laisse toujours passer.
- Si vous coupez le mode Ne pas déranger à la main pendant une plage, l'app ne le
  réactive **pas** avant la fin de la plage : votre décision est respectée.
- Si l'accès est retiré, l'app le dit au lieu de faire semblant.

### 📵 Deux cartes Zen et appels entrants (1.9.0, facultatif)

La 1.9.0 sépare l'écran Zen en **deux cartes distinctes** qui partagent la même échéance,
le même propriétaire du mode *Ne pas déranger* et la même alarme de transition :

| Carte | Signification |
|---|---|
| **Mode Zen — je préfère attendre avant d'appeler** | Bloque vos propres appels sortants (comportement historique) |
| **Appels entrants — contacts autorisés seulement** | Rejette les appels entrants pendant l'échéance Zen |

La seconde carte demande deux choses, uniquement quand vous appuyez dessus, jamais au lancement :

- le rôle **Filtrage des appels** (`ROLE_CALL_SCREENING`, `BIND_SCREENING_SERVICE`) : Android
  lie `ZenCallScreeningService` pendant la sonnerie pour laisser passer ou rejeter l'appel ;
- **`READ_CONTACTS`** : Android ne soumet pas à une application de filtrage les appels des
  numéros enregistrés dans le carnet sans cette permission. La recherche se fait en mémoire
  pendant l'appel ; le carnet n'est jamais copié, indexé, stocké ni transmis.

Les deux sont facultatifs et révocables. Sans eux, la première carte et tout le reste
continuent de fonctionner. Les numéros d'urgence et les trois contacts de confiance passent
toujours (fail-open en cas d'erreur ou de doute), et un appel entrant rejeté est inscrit au
journal local des blocages. Pendant le Zen, Android passe en *Ne pas déranger* `PRIORITY` :
la tuile allumée est normale, l'app rétablit le filtre précédent à l'échéance.

### 🔒 Engagement et portée du Zen (1.9.0)

Appuyer sur une puce de durée ouvre un dialogue avec deux choix : **quand la sortie est
possible** (tout de suite / 30 min / 2 h / jusqu'à l'échéance — 30 min présélectionné) et
**ce que le Zen protège** (appels sortants / appels entrants / les deux — sortants
présélectionné). Pendant le délai choisi, arrêter ou raccourcir le Zen est refusé **même
avec le code** ; les commandes de sortie de la portée choisie sont désactivées et l'app
affiche « Sortie possible à HH:mm ». La désinstallation reste possible et le dialogue le
dit. Aucune permission, aucun rôle, aucun service nouveau : simple préférence locale dans
le DataStore privé, écrite atomiquement avec l'échéance. Une échéance, un propriétaire
*Ne pas déranger*, une alarme.

### 📇 Cercle de confiance (whitelist)
Un onglet **Contacts** permet de désigner jusqu'à **3 personnes** dont les appels passent
toujours, même en pleine plage de protection.
- Le contact est choisi dans le répertoire Android (bouton **+**) : le sélecteur système
  ne prête que la fiche choisie. Jusqu'à la 1.8.0, l'app ne demandait jamais
  `READ_CONTACTS` ; depuis la **1.9.0**, la permission n'est demandée **que** si vous
  activez le filtrage des appels entrants (voir plus bas), et le carnet est consulté en
  mémoire pendant l'appel, jamais copié ni stocké.
- Le compteur `1 / 3` reste visible ; à 3, le bouton d'ajout disparaît.
- Comme couper une plage, **ajouter ou retirer** un contact exige le code : c'est une
  action qui modifie la protection.
- La comparaison se fait en **E.164**, donc `06 12 34 56 78`, `+33 6 12 34 56 78` et
  `0033612345678` sont reconnus comme le même numéro (via `libphonenumber`).
- Un appel autorisé est **limité à 3 minutes de conversation** : une pastille flottante
  affiche « Temps restant » et le chronomètre (`2:59 / 3:00`), la notification reprend la
  mention, et une vibration signale 0:30 puis 0:00.
  Le décompte part de la **connexion** (la sonnerie ne mange pas le temps de parole) et, à
  0:00, l'appel est **raccroché automatiquement** si la permission `ANSWER_PHONE_CALLS` est
  accordée. Cette permission est **facultative** : demandée pendant l'installation, elle
  peut être refusée et accordée plus tard depuis l'onglet Sécurité. Sans elle, la limite
  de 3 minutes reste un rappel visuel (pastille, notification, vibration).

### 🌬️ Écran de pause
Quand un appel est bloqué, un écran plein écran s'affiche (même verrouillé) :
- cercle de respiration animé et **vibration douce synchronisée** ;
- message bienveillant plutôt qu'un simple « Appel bloqué » ;
- bouton **Fermer** volontairement inactif quelques secondes.

### 🔔 Une seule alerte
Quand un appel est bloqué, **une** notification « Appel bloqué » s'affiche et vibre une fois.
Elle n'est jamais répétée : l'appel est déjà refusé, insister toutes les 30 secondes n'apporte
rien et pousse à couper les notifications de l'app. Elle disparaît d'un tap (écran de pause) ou
d'un balayage.

### 📜 Historique
Chaque décision est journalisée localement : numéro, date, statut
(`Bloqué`, `Autorisé (whitelist)`, `Fermé par l'utilisateur`).
Les entrées de plus de **90 jours** sont purgées automatiquement.

### 🔒 Verrou de protection
Un **code alphanumérique** (6 caractères minimum, au moins une lettre et un chiffre) est
**obligatoire dès la première ouverture** de l'app : impossible de l'ignorer, impossible de le
supprimer ensuite. Il empêche de couper la protection sur un coup de tête. Il n'est demandé
que pour les actions qui **affaiblissent** la protection — jamais pour bloquer un appel ou
ajouter une plage.
Voir la section [Verrou de protection](#verrou-de-protection).

### 🛡️ Robustesse
- **Aucun service permanent** : le blocage ne dépend pas de la survie de l'app — Telecom la
  relance à froid à chaque appel. Une seule alarme est posée, au début et à la fin d'une plage,
  pour rétablir le son quand *Silence pendant la pause* est actif.
- **Alarmes exactes** : si Android refuse les alarmes exactes alors que *Silence pendant la pause*
  est actif, un bandeau l'explique et ouvre le réglage système ; tant que l'autorisation reste
  refusée, le son peut revenir en retard.
- **Redémarrage** : la protection est ré-armée après un reboot ou une mise à jour.
- **Fail-open** : toute erreur, tout timeout ou une mort du service laisse passer l'appel.
  Le pire scénario est « l'appel passe », jamais « l'appel est perdu ».

---

## Verrou de protection

L'ennemi n'est pas un attaquant : c'est **vous**, dans un mauvais jour. Le verrou est donc
conçu pour résister à l'impulsivité, pas pour protéger un secret.

### Obligatoire, pas optionnel

Au premier lancement, l'app affiche un écran unique : **choisir le code**. Tant qu'il n'existe
pas, aucune plage, aucun rôle Telecom, aucun réglage n'est accessible. La version 1.1.0 laissait
le code facultatif : on pouvait activer la protection puis la couper sans jamais rien définir.
C'est corrigé : le code est créé à froid, avant tout le reste, et il ne peut plus être supprimé
depuis l'app (seul un **changement**, avec l'ancien code, est possible).

Le code est créé **verrouillé** : même dans les secondes qui suivent sa création, couper une
plage redemande le code. Pas de fenêtre de gratuité.

### Ce qui demande le code

| Action | Code requis |
|---|---|
| Couper une plage active | ✅ |
| Supprimer une plage (y compris Zen en cours) | ✅ |
| Changer le code | ✅ |
| Bloquer un appel, ajouter une plage, activer le Zen | ❌ |
| Consulter l'historique | ❌ |

### Comment il est stocké

- **PBKDF2-HMAC-SHA256**, sel aléatoire de 16 octets, **120 000 itérations**, 256 bits.
- Le code n'est **jamais** écrit en clair : seuls le sel, l'empreinte et le nombre d'itérations
  sont conservés dans DataStore.
- Comparaison à temps constant (`MessageDigest.isEqual`).
- L'état « déverrouillé » n'existe qu'**en mémoire** : il meurt avec le processus et retombe
  après **60 secondes** passées en arrière-plan.

### Temporisation progressive

Trois essais libres, puis 30 s, 1 min, 2 min, 4 min… jusqu'à **15 minutes** entre deux essais.
Le compteur est persisté : tuer l'app ne le remet pas à zéro ; redémarrer le téléphone non plus.

### Anti-désinstallation : retirée en 1.7.0

Les versions précédentes utilisaient un **administrateur d'appareil** (sans politique) pour
freiner une désinstallation impulsive. Il a été **retiré en 1.7.0** : Google Play considère
comme un usage abusif un administrateur dont l'unique effet est de bloquer la désinstallation,
et le bénéfice se limitait à deux taps de plus.

Désinstaller l'app redevient une action Android ordinaire. **Aucun administrateur d'appareil
n'est demandé, déclaré ni laissé par la 1.7.0.** La protection contre l'impulsion vit dans le
code, pas dans l'installeur.

> Si vous venez d'une 1.6.x et aviez activé l'ancien administrateur, Android peut encore
> lister Instant Pause dans *Paramètres → Sécurité → Applications d'administration*.
> Désactivez-le une fois à cet endroit : la 1.7.0 ne le déclare plus et ne peut pas le faire
> elle-même.

### Ce que le verrou ne fait pas

- Il ne bloque **pas** le lancement de l'app (choix assumé : la protection doit rester consultable).
- Il ne résiste pas à `adb`, au mode sans échec, ni à un effacement des données de l'app.
- Il n'empêche pas une désinstallation : rien dans l'app ne le peut.
- **Code oublié = aucune récupération possible** : il faut effacer les données de l'app
  (ce qui supprime aussi les plages) ou la désinstaller.

---

## Comment ça marche

Instant Pause exploite l'API **Android Telecom** `CallRedirectionService`, disponible depuis Android 10
via le rôle système `ROLE_CALL_REDIRECTION`.

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant T as Telecom
    participant S as CallRedirectionService
    participant D as Domaine
    participant P as PauseActivity

    U->>T: Appel sortant
    T->>S: onPlaceCall(handle, account, …)
    Note over S: Urgence ? → placeCallUnmodified()
    S->>D: ShouldBlockCallUseCase (async, timeout 2 s)
    D-->>S: Allow | Block
    alt Allow
        S->>T: placeCallUnmodified()
    else Block
        S->>T: cancelCall()
        S->>S: log + PauseForegroundService + notification
        S->>P: Écran de pause
    end
```

Points de conception importants :

1. **Aucune I/O sur le thread du callback Telecom** — la décision est calculée dans un
   `CoroutineScope(SupervisorJob + Dispatchers.IO)`, avec un timeout de 2 s.
2. **Une seule réponse par appel** — une garde `AtomicBoolean` par appel empêche la double réponse
   (qui provoquerait un `IllegalStateException` côté Telecom).
3. **Fail-open explicite** — chaque échec est journalisé, jamais silencieux.
4. **Notification synchrone dans `decline()`** — Telecom détruit le service juste après
   `cancelCall()` ; un `launch()` serait annulé avant exécution.

---

## Architecture

Organisation en quatre couches, sans dépendance du domaine vers l'UI ou Android.

Depuis la 1.8.0, **aucun service permanent ni watchdog ne tourne**. Un service `specialUse`
de courte durée ouvre l'écran de pause ; `BootReceiver` et `AlarmManager` ne font que
rétablir le mode sonore au démarrage et aux limites de plage.

```
app/src/main/java/com/instantpause/app/
├── CoolDownApplication.kt          # @HiltAndroidApp
├── data/
│   ├── datastore/ProtectionPrefs.kt    # DataStore : Zen, rôle, bandeau, empreinte du code
│   ├── local/                          # Room : entités, DAO, base, converters
│   └── repository/RepositoryImpls.kt   # Implémentations + purge 90 jours
├── di/                                 # Modules Hilt (DataStore, sécurité, hasher, horloge)
├── domain/
│   ├── model/Models.kt                 # Schedule, WhitelistEntry, BlockedLog
│   ├── phone/                          # PhoneNumberAnalyzer (interface) + implémentation
│   ├── repository/Repositories.kt      # Contrats
│   ├── security/                       # PassphrasePolicy, PBKDF2, temporisations, AppLockManager
│   └── usecase/ShouldBlockCallUseCase.kt  # Cœur métier : Allow / Block
├── system/
│   ├── CoolDownCallRedirectionService.kt  # Interception Telecom
│   ├── PauseForegroundService.kt          # Ouverture de l'UI depuis l'arrière-plan
│   ├── ProtectionAlarmScheduler.kt        # Une alarme aux bornes des plages (son)
│   ├── ProtectionAlarmReceiver.kt         # Réveil au début/à la fin d'une plage
│   ├── ProtectionAlertNotifier.kt         # Canaux + notifications
│   └── BootReceiver.kt                    # Après reboot / mise à jour
└── ui/
    ├── main/      # Accueil, bandeau d'aide, activation du rôle
    ├── schedule/  # Plages + historique (Compose)
    ├── security/  # Verrou : code, temporisations
    ├── pause/     # Écran de pause sensoriel
    ├── logs/      # Journal détaillé
    └── theme/     # Material 3
```

**Décision métier** (`ShouldBlockCallUseCase`) :

```
Urgence ?                  → Allow(EMERGENCY_NUMBER)   // jamais bloqué
Pas de protection active ? → Allow(PROTECTION_INACTIVE)
Whitelist ?                → Allow(WHITELISTED)        // prioritaire sur Zen et plages
Sinon                      → Block(EMERGENCY_MODE | SCHEDULE_WINDOW)
Erreur / timeout           → Allow(FAIL_OPEN)
```

---

## Stack technique

| Catégorie | Choix |
|---|---|
| Langage | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 (BOM 2026.02.01) |
| Injection de dépendances | Hilt 2.60.1 (KSP) |
| Base locale | Room 2.8.5 |
| Préférences | DataStore Preferences 1.2.1 |
| Numéros | libphonenumber 9.0.41 |
| Build | AGP 9.4.1 · JDK 17 |
| SDK | `minSdk 29` (Android 10) · `targetSdk 37` |

Aucune dépendance réseau, aucun analytics, aucun compte.

---

## Installation

### Téléchargement

Le dernier APK signé est dans les **[Releases](../../releases/latest)** :

**[⬇ InstantPause-1.9.2](../../releases/download/v1.9.2/InstantPause-1.9.2.apk)** - 6,8 Mo · Android 10+

La version précédente est **[⬇ InstantPause-1.9.1](../../releases/download/v1.9.1/InstantPause-1.9.1.apk)** - Android 10+.
Les deux utilisent le même paquet `com.instantpause.app` et la même clé de signature :
la 1.9.2 s'installe par-dessus la 1.8.0, la 1.9.0 ou la 1.9.1 en conservant vos données. Les builds de debug
utilisent `com.instantpause.app.debug` et peuvent coexister.

> La 1.8.0 est **disponible sur Google Play**. Son APK signé est également joint à la
> release `v1.8.0` et reste le téléchargement direct.

Google Play : **https://play.google.com/store/apps/details?id=com.instantpause.app** (1.8.0).

```bash
# Vérifier l'intégrité du fichier téléchargé
sha256sum InstantPause-1.9.2.apk
sha256sum InstantPause-1.9.1.apk
# 001642cdb50e8c8832098b443976a025a7a917a6dfb80ea17c016e914e694c5b
# 6418a6329d88eff668208588aa92ae5698681c10ebfb5f2ce8ce77d8c7aa695a
```

> 🔄 **Paquet renommé en 1.4.0** : les versions 1.3.x et antérieures utilisaient
> `com.cooldown.app`. Android ne sait pas passer d'un paquet à l'autre : pour installer la
> 1.4.0, **désinstallez d'abord l'ancienne version** (en désactivant son administrateur
> d'appareil depuis l'onglet Sécurité). Code, plages et contacts autorisés sont à recréer.

> ⚠️ Si une version de **debug** est déjà installée, désinstallez-la d'abord : la signature
> diffère, Android refusera la mise à jour (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Le paquet
> de debug est `com.instantpause.app.debug`.

> 🛡️ Certains antivirus préinstallés (AVG/Avast sur itel, Infinix…) affichent « application
> suspecte » pour tout APK installé hors Play Store. C'est une heuristique sur la **source**,
> pas une analyse du code : ne validez pas « SUPPRIMER ».

### Prérequis
- Android **10 (API 29)** ou supérieur.
- Le constructeur doit exposer le rôle **Call Redirection**
  (disponible sur la quasi-totalité des appareils, non garanti sur certains forks très modifiés).

### Étapes
1. Installez l'APK (release ou build locale).
2. Ouvrez l'app → **choisissez votre code de protection**. Il est obligatoire : l'écran ne se
   contourne pas, et le code ne pourra plus être supprimé ensuite.
3. Accordez **Passer et gérer des appels téléphoniques** (facultatif) : c'est ce qui permet
   de couper l'appel à 3 minutes. Vous pouvez refuser et l'accorder plus tard depuis
   l'onglet Sécurité — sans elle, un contact autorisé pourrait vous garder une heure au
   téléphone.
4. Acceptez le rôle **Redirection d'appels**.
5. Autorisez l'**affichage plein écran** (Android 14+) : le réglage Android s'ouvre
   automatiquement. Cette étape est proposée **une seule fois** et n'est pas bloquante —
   sans elle, l'écran de pause s'affiche comme une simple notification à toucher.
6. Accordez les permissions restantes :
   - **Notifications** (Android 13+) — pour l'alerte de blocage ;
   - **Affichage par-dessus les autres apps** — pour l'écran de pause.
7. Créez une plage horaire (ou activez le mode Zen) et testez avec un numéro neutre.

---

## Google Play

Instant Pause est **disponible sur Google Play** depuis le **11 décembre 2026**, avec la
version 1.8.0 (versionCode 19) dans **178 pays** :
**https://play.google.com/store/apps/details?id=com.instantpause.app**. L'application est
publiée sous l'identifiant **`com.instantpause.app`** — immuable une fois l'app créée dans
la Play Console.

| Élément | Valeur |
|---|---|
| Identifiant | `com.instantpause.app` (debug : `com.instantpause.app.debug`) |
| Format à déposer | **`.aab`** (`gradlew :app:bundleRelease`) |
| Cible | `targetSdk 37`, `minSdk 29` |
| Signature | keystore de release ; Play App Signing gère ensuite la clé de distribution |
| Collecte de données | **aucune** (voir [Confidentialité](#confidentialité)) |
| Politique de confidentialité | **https://ajanedouby.github.io/instant-pause-privacy/** |

La Play Console exigeait les éléments suivants pour la première publication (tous
complétés) :

1. une **URL de politique de confidentialité** publique — c'est chose faite :
   **https://ajanedouby.github.io/instant-pause-privacy/** (page GitHub Pages du dépôt public
   [`instant-pause-privacy`](https://github.com/AJANEDOUBY/instant-pause-privacy), générée
   depuis [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) et servie aussi en
   [Markdown](https://ajanedouby.github.io/instant-pause-privacy/PRIVACY_POLICY.md)) ;
2. le formulaire **Sécurité des données** — ici, tout est local : « aucune donnée collectée » ;
3. la **justification des permissions sensibles**, à rédiger au moment de l'envoi :
   - `ANSWER_PHONE_CALLS` (facultative) : couper à 3 minutes un appel vers un contact autorisé ;
   - service de premier plan `specialUse` : afficher l'écran de pause et le minuteur d'appel ;
   - `USE_FULL_SCREEN_INTENT` : afficher l'écran de pause par-dessus le verrouillage ;
4. la déclaration d'usage des **services de premier plan** (formulaire séparé).

> ⚠️ La revue Play est le point de friction, pas le code : `ANSWER_PHONE_CALLS` fait partie
> des permissions les plus scrutées. Le dépôt GitHub reste le canal de distribution des APK
> signés, indépendamment du Store.

---

## Compilation

```bash
# Cloner
git clone https://github.com/AJANEDOUBY/InstantPause-App.git
cd InstantPause-App

# APK de debug
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Tests unitaires
./gradlew :app:testDebugUnitTest
```

Sous Windows : `gradlew.bat`.

Le fichier `local.properties` (chemin du SDK) n'est pas versionné — Android Studio le génère
automatiquement, ou renseignez `sdk.dir=/chemin/vers/Android/Sdk`.

### Publier une release

Le script `release.ps1` enchaîne tout : tests, build release (R8), signature, vérification,
tag git et publication GitHub avec l'APK en asset.

```powershell
# Simulation complète, sans tag ni publication
.\release.ps1 -DryRun

# Avec des notes de release personnalisées
.\release.ps1 -Notes .\notes-1.8.0.md
```

Si les identifiants de signature sont renseignés (voir ci-dessous), Gradle produit directement un
APK signé : le script le vérifie au lieu de le re-signer. Sinon, il produit un APK non signé, que
le script zipaligne et signe lui-même avec le keystore.

Pour un dépôt sur Google Play, produire en plus le bundle :

```bash
./gradlew :app:bundleRelease
# → app/build/outputs/bundle/release/app-release.aab
```

### Signature : aucun secret dans le dépôt

`app/build.gradle.kts` ne contient **aucun** mot de passe : il est versionné. Les identifiants
de signature sont lus dans `local.properties` (ignoré par git) ou, à défaut, dans des variables
d'environnement — pratique pour une CI.

```properties
# local.properties — ne jamais committer (déjà dans .gitignore)
signing.storeFile=keystore/cooldown-release.jks
signing.storePassword=…
signing.keyAlias=cooldown
signing.keyPassword=…
```

Variables équivalentes : `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
`SIGNING_KEY_PASSWORD`.

Sans ces valeurs (ou sans keystore), le build **ne casse pas** : `assembleRelease` produit un
APK non signé, et `release.ps1` le signe avec `keystore/cooldown-release.jks`.

> ✅ Le mot de passe a figuré en clair dans `app/build.gradle.kts` jusqu'au commit `2fe34c4`.
> Il a été **changé** le 7 novembre 2026 et l'historique public a été **réécrit** avec
> `git filter-repo` le 8 novembre 2026. L'ancienne valeur est morte : elle n'ouvre plus le
> keystore, et Play App Signing n'a pas été affecté. Voir `docs/KEYSTORE.md`.

Prérequis :

- un **keystore** dans `keystore/cooldown-release.jks` (voir `.gitignore` : ce fichier ne doit
  **jamais** être committé) ;
- un **token GitHub** dans `$env:GITHUB_TOKEN`, ou des identifiants enregistrés
  auprès du gestionnaire d'identifiants git (`git credential approve`).

Le tag créé est `v<versionName>` ; il faut incrémenter `versionName`/`versionCode` dans
`app/build.gradle.kts` avant chaque publication.


---

## Tests

174 tests unitaires couvrent la logique métier, sans dépendance Android au runtime :

| Suite | Couverture |
|---|---|
| `ScheduleTest` (11) | fenêtres, bornes incluses/exclues, jours, franchissement de minuit |
| `ScheduleViewModelTest` (7) | le mode Zen ne crée aucune plage, durée ramenée dans les bornes, réduction soumise au code |
| `ShouldBlockCallUseCaseTest` (8) | urgence, mode Zen, plage, whitelist, expiration, région par défaut |
| `EmergencyNumberMatcherTest` (6) | 112/15/17/18/19, séparateurs, numéros ordinaires, région de secours |
| `DndControllerTest` (12) | filtre précédent mémorisé, coupure manuelle non réappliquée, restauration en fin de plage |
| `PauseMessagePolicyTest` (4) | saisie vide, espaces réduits, longueur bornée, phrase ordinaire conservée |
| `ProtectionPrefsTest` (3) | message enregistré, normalisation, effacement → phrase par défaut |
| `BlockStatusConvertersTest` (2) | mapping Room ↔ `BlockStatus`, valeur inconnue |
| `PassphrasePolicyTest` (7) | longueur, lettre + chiffre, normalisation, accents |
| `PassphraseHasherTest` (7) | déterminisme, sel, bon/mauvais code, empreinte corrompue |
| `LockoutPolicyTest` (4) | essais libres, doublement, plafond 15 min, compteur |
| `AppLockManagerTest` (20) | cycle de vie, code créé verrouillé, redémarrage, temporisation persistée, reverrouillage 60 s, changement/suppression, stockage en échec |
| `CallTimerTextTest` (3) | format `2:59 / 3:00`, secondes sur deux chiffres, chiffres latins quelle que soit la locale |
| `LanguageTagsTest` (5) | `fr-FR`/`es-419`/`FR`, langue non traduite → langue du téléphone |
| `OnboardingStageTest` (11) | ordre des étapes : code → raccrochage → rôle → plein écran → app |
| `ExactAlarmNoticeTest` (4) | bandeau alarmes exactes : API 31+, silence actif, autorisation absente, masqué sinon |
| `ExampleUnitTest` (1) | contrôle de bon fonctionnement du lanceur de tests |

Soit **174 tests** au total (le tableau ci-dessus liste les suites historiques ; les ajouts
1.8.0/1.9.0 couvrent les frontières DND, la politique de filtrage, le délai et la portée du
Zen, et les numéros d'urgence ; la 1.9.1 ajoute le bandeau d'alarmes exactes et la 1.9.2
corrige la consigne batterie).

```bash
./gradlew :app:testDebugUnitTest
# → app/build/reports/tests/testDebugUnitTest/index.html
```

Le use case dépend de l'interface `PhoneNumberAnalyzer` (et non de l'implémentation Android),
ce qui permet de l'exécuter avec des fakes en mémoire.

> Les scénarios impliquant Telecom (interception réelle, foreground services, notifications)
> doivent être validés sur un **appareil physique** : l'émulateur n'expose pas toujours le rôle
> `ROLE_CALL_REDIRECTION`.

---

## Permissions

| Permission | Raison |
|---|---|
| `BIND_CALL_REDIRECTION_SERVICE` | Accès au flux Telecom (accordé via le rôle système, pas par l'utilisateur) |
| `BIND_SCREENING_SERVICE` *(1.9.0)* | Rôle de filtrage : laisser passer ou rejeter un appel entrant pendant le Zen |
| `READ_CONTACTS` *(1.9.0, facultative)* | Permettre à Android de soumettre au filtrage les appels des contacts enregistrés — recherche en mémoire pendant l'appel uniquement |
| `POST_NOTIFICATIONS` | Alerte unique de blocage |
| `VIBRATE` | Retour haptique de l'écran de pause |
| `SYSTEM_ALERT_WINDOW` | Affichage de l'écran de pause au-dessus du dialer |
| `USE_FULL_SCREEN_INTENT` | Affichage sur écran verrouillé — proposé une fois à l'installation sur Android 14+ (non bloquant) |
| `RECEIVE_BOOT_COMPLETED` | Ré-armement après redémarrage |
| `SCHEDULE_EXACT_ALARM` | Réveil au début/à la fin d'une plage pour rétablir le son (uniquement si *Silence pendant la pause* est actif ; le bandeau ouvre le réglage des alarmes exactes, repli inexact si toujours refusée) |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Écran de pause et minuteur d'appel (de courte durée, aucun service permanent) |
| `ANSWER_PHONE_CALLS` | Raccrocher à 3:00 l'appel vers un contact autorisé — facultative, accordable plus tard depuis l'onglet Sécurité |
| `ACCESS_NOTIFICATION_POLICY` | Optionnel : active « Ne pas déranger » pendant une plage (accordée dans l'onglet Sécurité, désactivé par défaut) |

---

## Limites connues

- **Appels VoIP non couverts** (WhatsApp, Signal, Messenger, Telegram) — *prochain chantier,
  hors périmètre de la 1.8.x*. Ces apps ne composent pas via Telecom : elles ouvrent leur propre
  flux audio, et `CallScreeningService` n'est jamais consulté. Aucune API Android ne permet à
  une app tierce de voir ni de refuser un appel VoIP. Concrètement, pendant une plage
  protégée :
  - un appel WhatsApp ou Signal part **normalement** ;
  - Instant Pause ne le voit pas, ne l'affiche pas dans l'historique et ne montre pas l'écran
    de pause ;
  - seuls les **appels téléphoniques classiques** sont couverts.

  La seule piste réaliste est un **service d'accessibilité** qui repère l'ouverture de la
  fenêtre d'appel et superpose l'écran de pause. Trois raisons de ne pas l'avoir fait :
  1. le blocage serait **partiel et tardif** : on peut interposer un écran avant la connexion,
     pas annuler un appel déjà établi ;
  2. la permission « Accessibilité » donne lecture de **tout** ce qui s'affiche, messages
     compris ; pour une app qui vend la tranquillité, ce compromis doit être choisi
     explicitement par l'utilisateur, pas hérité d'une mise à jour ;
  3. la détection dépend du libellé et de la structure de l'UI de chaque app : elle casse à
     chaque refonte de WhatsApp ou de Signal.

  En attendant, le périmètre est assumé et affiché comme tel : **les appels d'applications ne
  sont pas bloqués**. Voir la [feuille de route](#feuille-de-route).
- **Numéros d'urgence** : volontairement hors périmètre, et **non testables** en développement.
- **Raccrochage à 3:00 conditionné à `ANSWER_PHONE_CALLS` (facultative)** :
  `TelecomManager.endCall()`, seule API qui permette à une app tierce de couper une ligne,
  exige cette permission. Refusée ou retirée, l'appel n'est pas coupé : la limite de
  3 minutes reste un rappel visuel (pastille, notification, vibration). Une fois accordée,
  l'appel est coupé net à la fin du minuteur. La pastille disparaît d'elle-même au
  raccrochage ; si l'appel n'a jamais abouti (occupé, non décroché), elle peut rester
  jusqu'à l'échéance des 3 minutes.
- **Rôle révocable** : si le système retire `ROLE_CALL_REDIRECTION` (autre app de filtrage,
  mise à jour), la protection s'arrête ; l'app le détecte et affiche un bandeau.
- **Verrou contournable** : le code protège les réglages de l'app, pas le système. Un
  `adb`, un effacement des données, le mode sans échec ou une désinstallation depuis les
  Paramètres restent possibles. Voir [Verrou de protection](#verrou-de-protection).
- **Réponse interactive** : l'autorisation en un tap (`allowInteractiveResponse` de Telecom)
  n'est pas encore implémentée — le blocage est binaire.
- **Fork constructeur** : les surcouches très agressives (gestion batterie, autostart) peuvent
  **retarder le `BOOT_COMPLETED`** au point de ne jamais le délivrer.
  Sur ces appareils (itel/Transsion, Xiaomi, Infinix…), autorisez Instant Pause dans
  **Démarrage automatique** et **sans restriction d'énergie**. L'app affiche un bandeau
  ambre tant que l'exemption d'énergie manque.
  L'interception d'appel, elle, **continue de fonctionner** : Telecom relance le processus
  à froid à chaque appel.

---

## Feuille de route

- [ ] Réponse interactive via `redirectCall()` (autoriser l'appel depuis l'écran de pause)
- [ ] Blocage des appels VoIP : overlay via service d'accessibilité à l'ouverture de
      WhatsApp/Signal/Telegram pendant une plage protégée (code ou respiration pour entrer).
      **Reporté** — voir [Limites connues](#limites-connues) pour les compromis à trancher
      avant d'écrire du code.
- [ ] Plages par défaut proposées au premier lancement
- [ ] Import de contacts pour la whitelist
- [ ] Statistiques (appels évités par semaine)
- [ ] Widget / tuile de réglages rapides pour le mode Zen
- [ ] Tests instrumentés (PauseActivity, foreground services)

---

## Confidentialité

La politique complète est dans [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) et publiée en ligne sur
**https://ajanedouby.github.io/instant-pause-privacy/**.

- **Aucune connexion réseau.** L'app ne contient ni client HTTP ni SDK publicitaire.
- **Aucun compte, aucun identifiant.**
- Plages, whitelist et historique restent dans le stockage privé de l'application
  (Room + DataStore).
- `android:allowBackup="false"` : pas de sauvegarde cloud automatique des données.
- L'historique des appels d'Instant Pause est **distinct** du journal d'appels système.

---

## Avertissement

Instant Pause est un outil d'auto-discipline, pas un dispositif médical ni un contrôle parental.
Il ne remplace pas un accompagnement professionnel si vos difficultés sont liées à votre santé.

Testez toujours l'application avec un **numéro neutre** avant de compter dessus au quotidien.
