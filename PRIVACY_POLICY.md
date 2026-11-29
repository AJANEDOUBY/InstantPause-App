
# Privacy Policy — Instant Pause

**English** · [Español](#política-de-privacidad--instant-pause) · [Français](#politique-de-confidentialité--instant-pause)

**Last updated: 29 November 2026**

Instant Pause (`com.instantpause.app`) is an Android app that helps you resist impulsive calls.
This policy explains, plainly, what data the app uses and what it does not do with it.

## In one sentence

**Instant Pause collects nothing, sends nothing and has no Internet access.** Everything the app
knows stays on your phone, in its private storage.

## 1. Data controller

The app's publisher is **JANEDOUBY** (Instant Pause project, formerly CoolDown).

Contact: **janedouby@gmail.com** — or, for a public report,
<https://github.com/AJANEDOUBY/instant-pause-privacy/issues>

As no data is transmitted to the publisher, there is no processing register to consult: the app
has no server.

## 2. Data processed, and only on your device

The app stores locally the information it needs to work:

| Data | Purpose | Storage |
|---|---|---|
| Protection code | Verify that it is really you before weakening the protection | Salted PBKDF2 hash (the code is **never** stored in plain text) |
| Time windows | Know when to intercept calls | Private Room database (`cooldown.db`) |
| Allowed contacts | Let certain calls through, hung up at 3 minutes | Name, international number, displayed number, region |
| Block log | Show you the intercepted calls | Number, timestamp, reason — **purged after 90 days** |
| Settings | Protection state, Zen mode, preferences | Private DataStore (`cooldown_prefs`) |

This data is stored in the app's **private directory**, which other apps cannot read on a
non-rooted device.

### Allowed contacts

You pick a contact with the **Android contact picker**. The app does **not** request the
`READ_CONTACTS` permission: Android only hands it the entry you explicitly selected. The full
address book stays out of the app's reach.

### The call identifier

To decide whether a call should be intercepted, the app receives the dialled number from Android,
at the time of the call, through the **Call redirection** role you granted. That number is
analysed in memory, then kept in the local log described above. It is not transmitted to anyone.

### The silent mode

If you turn on **Silence during the pause**, the app switches the phone to *Do Not Disturb -
priority only* for the duration of your windows, and remembers the exact setting that was in place
before, so it can put it back afterwards. Whether priority calls, repeat callers or messaging apps
still notify you depends entirely on your own Android Do Not Disturb settings. That previous value
is stored locally, in the app's private settings, and never transmitted. If you change the sound
mode yourself during a window, the app steps back and does not re-apply its own. If you uninstall
the app or revoke Do Not Disturb access while a window is active, Android keeps *Do Not Disturb*
enabled until you turn it off manually in your phone's quick settings.

The app does not override those rules and does not promise that a given app will be blocked. The permission gives access to the Do Not Disturb mode only — the app never reads the content of your notifications.

### Background operation

Since version 1.8.0, the app runs **no permanent background service and no watchdog**. After a
reboot, or at the start and end of a window, Android's exact alarm and boot receiver wake the app
only long enough to restore the sound mode; nothing keeps running between those moments.

## 3. What the app does not do

- **No network connection.** The app does not declare the `INTERNET` permission and embeds no
  HTTP client.
- **No account.** No sign-up, no email address, no identifier.
- **No analytics, no crash reporting, no advertising SDK.**
- **No sharing with third parties.** No data is sold, rented or transmitted.
- **No advertising, no profiling.**
- **No access** to your SMS, location, microphone, camera or address book.

## 4. Permissions requested and why

| Permission | Why |
|---|---|
| **Call redirection** role (Telecom) | Intercept the outgoing call to show the pause screen |
| `ANSWER_PHONE_CALLS` *(optional)* | Automatically hang up at 3 minutes a call to an allowed contact. If refused, blocking and the timer still work; only the automatic hang-up is off |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Show the pause screen over the call screen or the lock screen |
| `POST_NOTIFICATIONS` / `VIBRATE` | Block alert and haptic feedback |
| `RECEIVE_BOOT_COMPLETED` | Re-enable protection after a reboot |
| `SCHEDULE_EXACT_ALARM` | Wake the app at the start and end of your windows to restore the sound, only if you enabled *Silence during the pause* |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Briefly show the pause screen and the call timer — no permanent background service |
| `ACCESS_NOTIFICATION_POLICY` (Do Not Disturb access) | Switch to *Do Not Disturb - priority only* during your windows, **only if you turn that option on**. The sound mode set before the window is restored afterwards |

Each permission can be revoked in the Android settings. Removing the Call redirection role disables
the protection itself: this is deliberate, the app cannot prevent it. The optional hang-up
permission can be refused or removed without affecting blocking; only the automatic end of the
call is lost.

## 5. Retention

- Windows, contacts and settings: **until the app is uninstalled**.
- Block log: **90 days** maximum, purged automatically.
- Protection code: hash kept until it is changed or the app is uninstalled.
- If you uninstall the app **while a pause window is active**, Android may keep the Do Not Disturb filter on: turn it off in *Settings → Sound → Do Not Disturb* (or *Notifications → Do Not Disturb*, depending on your Android version). The app cannot do it once it is gone.

## 6. Your rights (GDPR)

You have the right to access, rectify, erase, restrict and object. As no data is transmitted to
the publisher, these rights are exercised **directly in the app**:

- **Access and rectification**: windows, contacts and settings are visible and editable in the app
  (with the code).
- **Erasure**: uninstall the app, or clear its data from
  *Settings → Apps → Instant Pause → Storage*. Everything disappears with the private storage.

Legal basis: performance of the service you request (Article 6(1)(b) GDPR). No processing takes
place without your action.

## 7. Security

The code is kept as a PBKDF2 hash with a random salt and constant-time comparison. Data resides in
the Android sandbox. The app contains no API key, no server secret, and therefore nothing to steal
remotely.

## 8. Children

The app is not intended for children under 13 and collects no data about them.

## 9. Changes

Any change to this policy will be published at this address and dated at the top of the document.
If a future version introduced data processing (for example optional synchronisation), it would
state so explicitly before activation.

---

# Política de privacidad — Instant Pause

[English](#privacy-policy--instant-pause) · **Español** · [Français](#politique-de-confidentialité--instant-pause)

**Última actualización: 29 de noviembre de 2026**

Instant Pause (`com.instantpause.app`) es una aplicación Android que te ayuda a resistir las
llamadas impulsivas. Esta política explica, sin rodeos, qué datos utiliza la aplicación y qué no
hace con ellos.

## En una frase

**Instant Pause no recoge nada, no envía nada y no tiene acceso a Internet.** Todo lo que la
aplicación sabe se queda en tu teléfono, en su espacio de almacenamiento privado.

## 1. Responsable del tratamiento

El editor de la aplicación es **JANEDOUBY** (proyecto Instant Pause, anteriormente CoolDown).

Contacto: **janedouby@gmail.com** — o, para una denuncia pública,
<https://github.com/AJANEDOUBY/instant-pause-privacy/issues>

Como no se transmite ningún dato al editor, no existe ningún registro de tratamiento que
consultar: la aplicación no tiene servidor.

## 2. Datos tratados, y únicamente en tu dispositivo

La aplicación guarda localmente la información necesaria para funcionar:

| Dato | Finalidad | Almacenamiento |
|---|---|---|
| Código de protección | Comprobar que eres realmente tú antes de debilitar la protección | Huella PBKDF2 con sal (el código **nunca** se guarda en claro) |
| Franjas horarias | Saber cuándo interceptar las llamadas | Base Room privada (`cooldown.db`) |
| Contactos autorizados | Dejar pasar ciertas llamadas, colgadas a los 3 minutos | Nombre, número en formato internacional, número mostrado, región |
| Registro de bloqueos | Mostrarte las llamadas interceptadas | Número, fecha y hora, motivo — **purgado a los 90 días** |
| Ajustes | Estado de la protección, modo Zen, preferencias | DataStore privado (`cooldown_prefs`) |

Estos datos se guardan en el **directorio privado de la aplicación**, que las demás aplicaciones
no pueden leer en un dispositivo no rooteado.

### Los contactos autorizados

Eliges un contacto con el **selector de contactos de Android**. La aplicación **no** solicita el
permiso `READ_CONTACTS`: Android solo le entrega la ficha que has designado explícitamente. La
agenda completa queda fuera del alcance de la aplicación.

### El identificador de llamada

Para decidir si una llamada debe interceptarse, la aplicación recibe de Android el número marcado,
en el momento de la llamada, mediante el rol **Redirección de llamadas** que has concedido. Ese
número se analiza en memoria y luego se conserva en el registro local descrito arriba. No se
transmite a nadie.

### El modo silencioso

Si activas **Silencio durante la pausa**, la aplicación pone el teléfono en *No molestar - solo
prioridad* mientras duran tus franjas, y recuerda el ajuste exacto que había antes para
restablecerlo después. El filtrado de llamadas prioritarias, llamadas repetidas o aplicaciones de
mensajería depende exclusivamente de tus propios ajustes de No molestar en Android. Ese valor
anterior se guarda localmente, en los ajustes privados de la aplicación, y no se transmite nunca.
Si cambias tú mismo el modo de sonido durante una franja, la aplicación se aparta y no vuelve a
imponer el suyo. Si desinstalas la aplicación o retiras el acceso a No molestar mientras una franja
está activa, Android mantendrá activado el modo *No molestar* hasta que lo desactives manualmente
en los ajustes rápidos del teléfono.

La aplicación no modifica esas reglas y no promete que una aplicación concreta quede bloqueada. El permiso da acceso únicamente al modo No molestar: la aplicación nunca lee el contenido de tus notificaciones.

### Funcionamiento en segundo plano

Desde la versión 1.8.0, la aplicación **no mantiene ningún servicio permanente ni watchdog** en
segundo plano. Tras un reinicio, o al inicio y al final de una franja, la alarma exacta de Android
y el receptor de arranque despiertan la aplicación solo el tiempo necesario para restablecer el
modo de sonido; nada sigue ejecutándose entre esos momentos.

## 3. Lo que la aplicación no hace

- **Ninguna conexión de red.** La aplicación no declara el permiso `INTERNET` y no incluye ningún
  cliente HTTP.
- **Ninguna cuenta.** Sin registro, sin correo electrónico, sin identificador.
- **Sin analítica, sin informes de fallos, sin SDK publicitario.**
- **Ningún intercambio con terceros.** Ningún dato se vende, se alquila ni se transmite.
- **Sin publicidad, sin perfilado.**
- **Ningún acceso** a tus SMS, tu ubicación, tu micrófono, tu cámara ni tu agenda.

## 4. Permisos solicitados y motivos

| Permiso | Motivo |
|---|---|
| Rol **Redirección de llamadas** (Telecom) | Interceptar la llamada saliente para mostrar la pantalla de pausa |
| `ANSWER_PHONE_CALLS` *(opcional)* | Colgar automáticamente a los 3 minutos una llamada a un contacto autorizado. Si se rechaza, el bloqueo y el temporizador siguen funcionando; solo se pierde el colgado automático |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Mostrar la pantalla de pausa sobre la pantalla de llamada o de bloqueo |
| `POST_NOTIFICATIONS` / `VIBRATE` | Aviso de bloqueo y respuestas hápticas |
| `RECEIVE_BOOT_COMPLETED` | Reactivar la protección tras un reinicio |
| `SCHEDULE_EXACT_ALARM` | Despertar la app al inicio y al final de tus franjas para restablecer el sonido, solo si activaste *Silencio durante la pausa* |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Mostrar puntualmente la pantalla de pausa y el temporizador de llamada — sin servicio permanente en segundo plano |
| `ACCESS_NOTIFICATION_POLICY` (acceso a No molestar) | Activar *No molestar - solo prioridad* durante tus franjas, **solo si activas esa opción**. El modo de sonido anterior se restablece después |

Cada permiso puede retirarse desde los ajustes de Android. Retirar el rol de Redirección de
llamadas desactiva la protección: es voluntario, la aplicación no puede impedirlo. El permiso de
colgado es opcional y puede rechazarse o retirarse sin afectar al bloqueo; solo se pierde el fin
automático de la llamada.

## 5. Plazo de conservación

- Franjas, contactos y ajustes: **hasta la desinstalación** de la aplicación.
- Registro de bloqueos: **90 días** como máximo, purgado automáticamente.
- Código de protección: huella conservada hasta su modificación o la desinstalación.
- Si desinstalas la aplicación **con una franja de pausa activa**, Android puede mantener activado el filtro No molestar: desactívalo en *Ajustes → Sonido → No molestar* (o *Notificaciones → No molestar*, según tu versión de Android). La aplicación ya no puede hacerlo cuando desaparece.

## 6. Tus derechos (RGPD)

Tienes derecho de acceso, rectificación, supresión, limitación y oposición. Como no se transmite
ningún dato al editor, estos derechos se ejercen **directamente en la aplicación**:

- **Acceso y rectificación**: las franjas, los contactos y los ajustes son visibles y modificables
  en la aplicación (con el código).
- **Supresión**: desinstala la aplicación o borra sus datos desde
  *Ajustes → Aplicaciones → Instant Pause → Almacenamiento*. Todo desaparece con el almacenamiento
  privado.
- **Sin bloqueo de desinstalación**: la aplicación no declara ningún
  administrador de dispositivos. Desinstalarla vuelve a ser una acción normal de Android: si
  una franja está activa, desactívala antes con tu código para no dejar el filtro No molestar
  activado. Es una barrera contra ti mismo, no una retención de datos.

Base legal: ejecución del servicio que solicitas (artículo 6.1.b del RGPD). Ningún tratamiento
tiene lugar sin tu acción.

## 7. Seguridad

El código se conserva como una huella PBKDF2 con sal aleatoria y comparación en tiempo constante.
Los datos residen en el entorno aislado de Android. La aplicación no contiene ninguna clave de API
ni ningún secreto de servidor, y por tanto nada que robar a distancia.

## 8. Menores

La aplicación no está destinada a menores de 13 años y no recoge ningún dato sobre ellos.

## 9. Cambios

Cualquier evolución de esta política se publicará en esta dirección y se fechará en la cabecera del
documento. Si una versión futura introdujera un tratamiento de datos (por ejemplo, una
sincronización opcional), lo indicaría explícitamente antes de activarse.

---
# Politique de confidentialité — Instant Pause

[English](#privacy-policy--instant-pause) · [Español](#política-de-privacidad--instant-pause) · **Français**

**Dernière mise à jour : 29 novembre 2026**

Instant Pause (`com.instantpause.app`) est une application Android qui vous aide à résister aux
appels impulsifs. Cette politique explique, sans détour, quelles données l'application utilise et
ce qu'elle n'en fait pas.

## En une phrase

**Instant Pause ne collecte rien, n'envoie rien et n'a pas accès à Internet.** Tout ce que
l'application sait reste sur votre téléphone, dans son espace de stockage privé.

## 1. Responsable du traitement

L'éditeur de l'application est **JANEDOUBY** (projet Instant Pause, anciennement CoolDown).

Contact : **janedouby@gmail.com** — ou, pour un signalement public,
<https://github.com/AJANEDOUBY/instant-pause-privacy/issues>

Aucune donnée n'étant transmise à l'éditeur, il n'existe pas de registre de traitement à
consulter : l'application n'a aucun serveur.

## 2. Données traitées, et uniquement sur votre appareil

L'application enregistre localement les informations nécessaires à son fonctionnement :

| Donnée | Finalité | Stockage |
|---|---|---|
| Code de protection | Vérifier que c'est bien vous avant d'affaiblir la protection | Empreinte PBKDF2 salée (le code n'est **jamais** stocké en clair) |
| Plages horaires | Savoir quand intercepter les appels | Base Room privée (`cooldown.db`) |
| Contacts autorisés | Laisser passer certains appels, coupés à 3 minutes | Nom, numéro au format international, numéro affiché, région |
| Journal des blocages | Vous montrer les appels interceptés | Numéro, horodatage, motif — **purgé au-delà de 90 jours** |
| Réglages | État de la protection, mode Zen, préférences | DataStore privé (`cooldown_prefs`) |

Ces données sont stockées dans le **répertoire privé de l'application**, que les autres
applications ne peuvent pas lire sur un appareil non rooté.

### Les contacts autorisés

Vous choisissez un contact avec le **sélecteur de contacts d'Android**. L'application ne demande
**pas** la permission `READ_CONTACTS` : Android ne lui transmet que la fiche que vous avez
explicitement désignée. Le répertoire complet reste hors de portée de l'application.

### L'identifiant d'appel

Pour décider si un appel doit être intercepté, l'application reçoit de la part d'Android le numéro
composé, au moment de l'appel, via le rôle **Redirection d'appels** que vous avez accordé. Ce
numéro est analysé en mémoire, puis conservé dans le journal local décrit ci-dessus. Il n'est
transmis à personne.

### Le mode silencieux

Si vous activez **Silence pendant la pause**, l'application passe le téléphone en *Ne pas déranger
- prioritaires uniquement* pendant la durée de vos plages, et mémorise le réglage exact en place
avant, pour le rétablir ensuite. Le filtrage des appels prioritaires, des appels répétés ou des
applications de messagerie dépend uniquement de vos propres réglages Android *Ne pas déranger*.
Cette valeur précédente est stockée localement, dans les réglages privés de l'application, et
n'est jamais transmise. Si vous changez vous-même le mode sonore pendant une plage, l'application
s'efface et ne réapplique pas le sien. Si vous désinstallez l'application ou lui retirez l'accès
*Ne pas déranger* pendant qu'une plage est active, Android maintient le mode *Ne pas déranger*
activé jusqu'à ce que vous le désactiviez manuellement dans les réglages rapides du téléphone.

L'application ne contourne pas ces règles et ne promet pas qu'une application donnée sera bloquée. La permission ne donne accès qu'au mode Ne pas déranger : l'application ne lit jamais le contenu de vos notifications.

### Fonctionnement en arrière-plan

Depuis la version 1.8.0, l'application **ne maintient aucun service permanent ni watchdog** en
arrière-plan. Après un redémarrage, ou au début et à la fin d'une plage, l'alarme exacte d'Android
et le récepteur de démarrage réveillent l'application juste le temps de rétablir le mode sonore ;
rien ne continue de tourner entre ces moments.

## 3. Ce que l'application ne fait pas

- **Aucune connexion réseau.** L'application ne déclare pas la permission `INTERNET` et n'embarque
  aucun client HTTP.
- **Aucun compte.** Pas d'inscription, pas d'e-mail, pas d'identifiant.
- **Aucun analytics, aucun rapport de crash, aucun SDK publicitaire.**
- **Aucun partage avec un tiers.** Aucune donnée n'est vendue, louée ni transmise.
- **Aucune publicité, aucun profilage.**
- **Aucun accès** à vos SMS, votre position, votre micro, votre caméra ou votre répertoire.

## 4. Permissions demandées et raisons

| Permission | Pourquoi |
|---|---|
| Rôle **Redirection d'appels** (Telecom) | Intercepter l'appel sortant pour afficher l'écran de pause |
| `ANSWER_PHONE_CALLS` *(facultative)* | Raccrocher automatiquement à 3 minutes un appel vers un contact autorisé. Refusée, le blocage et le minuteur fonctionnent toujours ; seule la coupure automatique est désactivée |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Afficher l'écran de pause par-dessus l'écran d'appel ou de verrouillage |
| `POST_NOTIFICATIONS` / `VIBRATE` | Alerte de blocage et retours haptiques |
| `RECEIVE_BOOT_COMPLETED` | Réactiver la protection après un redémarrage |
| `SCHEDULE_EXACT_ALARM` | Réveiller l'application au début et à la fin de vos plages pour rétablir le son, uniquement si vous activez *Silence pendant la pause* |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Afficher ponctuellement l'écran de pause et le minuteur d'appel — aucun service permanent en arrière-plan |
| `ACCESS_NOTIFICATION_POLICY` (accès « Ne pas déranger ») | Activer *Ne pas déranger - prioritaires uniquement* pendant vos plages, **uniquement si vous activez cette option**. Le mode sonore d'avant la plage est rétabli ensuite |

Chaque permission peut être retirée depuis les réglages Android. Retirer le rôle Redirection
d'appels désactive la protection elle-même : c'est volontaire, l'application ne peut pas vous en
empêcher. La permission de raccrochage est facultative : la refuser ou la retirer ne change rien au
blocage, seule la coupure automatique de l'appel est perdue.

## 5. Durée de conservation

- Plages, contacts et réglages : **jusqu'à la désinstallation** de l'application.
- Journal des blocages : **90 jours** au maximum, purgé automatiquement.
- Code de protection : empreinte conservée jusqu'à sa modification ou la désinstallation.
- Si vous désinstallez l'application **alors qu'une plage de pause est active**, Android peut laisser le filtre Ne pas déranger activé : désactivez-le dans *Paramètres → Son → Ne pas déranger* (ou *Notifications → Ne pas déranger*, selon votre version d'Android). L'application ne peut plus le faire une fois désinstallée.

## 6. Vos droits (RGPD)

Vous disposez d'un droit d'accès, de rectification, d'effacement, de limitation et d'opposition.
Comme aucune donnée n'est transmise à l'éditeur, ces droits s'exercent **directement dans
l'application** :

- **Accès et rectification** : plages, contacts et réglages sont visibles et modifiables dans
  l'application (avec le code).
- **Effacement** : désinstallez l'application, ou effacez ses données depuis
  *Paramètres → Applications → Instant Pause → Stockage*. Tout disparaît avec le stockage privé.

Base légale : exécution du service que vous demandez (article 6.1.b du RGPD). Aucun traitement n'a
lieu sans votre action.

## 7. Sécurité

Le code est conservé sous forme d'empreinte PBKDF2 avec sel aléatoire et comparaison à temps
constant. Les données résident dans le bac à sable Android. L'application ne contient aucune clé
d'API, aucun secret serveur, et donc rien à dérober à distance.

## 8. Enfants

L'application n'est pas destinée aux enfants de moins de 13 ans et ne collecte aucune donnée les
concernant.

## 9. Modifications

Toute évolution de cette politique sera publiée à cette adresse et datée en tête de document. Si
une version future introduisait un traitement de données (par exemple la synchronisation
optionnelle), elle le signalerait explicitement avant activation.
