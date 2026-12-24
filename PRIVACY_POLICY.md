
# Privacy Policy — Instant Pause

**English** · [Español](#política-de-privacidad--instant-pause) · [Français](#politique-de-confidentialité--instant-pause) · [简体中文](#zh) · [हिन्दी](#hi)

**Last updated: 24 December 2026**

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

You pick a contact with the **Android contact picker**, and only the entry you explicitly selected
is stored locally. Up to and including 1.8.0 the app never requested `READ_CONTACTS`.

From **1.9.0**, if you switch on *Incoming calls — contacts only* in Zen mode, the app asks
for `READ_CONTACTS` (and for the **Call screening** role, see below). This is an Android constraint:
calls from numbers already saved in your address book are not submitted to a screening app unless
it holds that permission. The check happens **in memory, at the moment of the incoming call**, to
decide whether the caller is one of your contacts. The app does not copy, index, store or transmit
your address book, and no contact data is added to the local tables above. Refusing the permission
leaves the rest of the app working; only calls from saved contacts cannot be filtered.

### The call identifier

To decide whether a call should be intercepted, the app receives the dialled number from Android,
at the time of the call, through the **Call redirection** role you granted. That number is
analysed in memory, then kept in the local log described above. It is not transmitted to anyone.

With the **Call screening** role (1.9.0, optional), Android also hands over the incoming
caller's number during the ring. The same rules apply: analysed in memory, and — only when the
call is actually rejected — written to the local block log. Emergency numbers and your three
trusted contacts are always let through.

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

### Zen engagement (1.9.0)

At the start of a Zen period you may choose when it can be stopped and what it protects
(outgoing calls, incoming calls, or both). These two choices, plus the resulting exit
time, are stored only as local preferences in the app's private DataStore, alongside the
Zen deadline. They contain no personal data, are never transmitted, and ask for no new
permission, role or service. Uninstalling the app remains possible; the dialog says so.

## 3. What the app does not do

- **No network connection.** The app does not declare the `INTERNET` permission and embeds no
  HTTP client.
- **No account.** No sign-up, no email address, no identifier.
- **No analytics, no crash reporting, no advertising SDK.**
- **No sharing with third parties.** No data is sold, rented or transmitted.
- **No advertising, no profiling.**
- **No access** to your SMS, location, microphone or camera. From 1.9.0, the address book is
  queried **in memory only** when you opt into incoming-call filtering, as described above; nothing
  from it is copied or sent anywhere.

## 4. Permissions requested and why

| Permission | Why |
|---|---|
| **Call redirection** role (Telecom) | Intercept the outgoing call to show the pause screen |
| **Call screening** role (Telecom) *(1.9.0, optional)* | Decide, during the ring, whether to reject an incoming call while Zen mode is active. Asked only from the *Incoming calls* card |
| `READ_CONTACTS` *(1.9.0, optional)* | Let Android submit calls from saved contacts to the screening service. Used in memory at call time only; the address book is never copied, stored or transmitted |
| `ANSWER_PHONE_CALLS` *(optional)* | Automatically hang up at 3 minutes a call to an allowed contact. If refused, blocking and the timer still work; only the automatic hang-up is off |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Show the pause screen over the call screen or the lock screen |
| `POST_NOTIFICATIONS` / `VIBRATE` | Block alert and haptic feedback |
| `RECEIVE_BOOT_COMPLETED` | Re-enable protection after a reboot |
| `SCHEDULE_EXACT_ALARM` | Wake the app at the start and end of your windows to restore the sound, only if you enabled *Silence during the pause*. If Android denies exact alarms, a banner explains it and opens the system setting |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Briefly show the pause screen and the call timer — no permanent background service |
| `ACCESS_NOTIFICATION_POLICY` (Do Not Disturb access) | Switch to *Do Not Disturb - priority only* during your windows, **only if you turn that option on**. The sound mode set before the window is restored afterwards |

Each permission can be revoked in the Android settings. Removing the Call redirection role disables
the protection itself: this is deliberate, the app cannot prevent it. The optional hang-up
permission can be refused or removed without affecting blocking; only the automatic end of the
call is lost. Removing the Call screening role or `READ_CONTACTS` disables incoming-call filtering
only — outgoing blocking, Zen mode, time windows and the trusted circle keep working.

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

[English](#privacy-policy--instant-pause) · **Español** · [Français](#politique-de-confidentialité--instant-pause) · [简体中文](#zh) · [हिन्दी](#hi)

**Última actualización: 24 de diciembre de 2026**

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

Eliges un contacto con el **selector de contactos de Android** y solo se guarda localmente la
ficha que has designado explícitamente. Hasta la 1.8.0 inclusive, la aplicación nunca solicitó
`READ_CONTACTS`.

Desde la **1.9.0**, si activas *Llamadas entrantes: solo contactos* en el modo Zen, la
aplicación pide `READ_CONTACTS` (y el rol **Filtrado de llamadas**, más abajo). Es una limitación
de Android: las llamadas de números guardados en la agenda no se entregan a una app de filtrado si
no tiene ese permiso. La comprobación se hace **en memoria, en el momento de la llamada entrante**,
para saber si quien llama es uno de tus contactos. La aplicación no copia, indexa, guarda ni
transmite tu agenda, y no añade ningún dato de contactos a las tablas locales anteriores.
Rechazar el permiso no afecta al resto: solo las llamadas de contactos guardados dejan de poder
filtrarse.

### El identificador de llamada

Para decidir si una llamada debe interceptarse, la aplicación recibe de Android el número marcado,
en el momento de la llamada, mediante el rol **Redirección de llamadas** que has concedido. Ese
número se analiza en memoria y luego se conserva en el registro local descrito arriba. No se
transmite a nadie.

Con el rol **Filtrado de llamadas** (1.9.0, opcional), Android también entrega el número de
quien llama mientras suena. Se aplican las mismas reglas: se analiza en memoria y, solo si la
llamada se rechaza de verdad, se escribe en el registro local de bloqueos. Los números de
emergencia y tus tres contactos de confianza pasan siempre.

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

### Compromiso Zen (1.9.0)

Al iniciar un Zen puedes elegir cuándo se podrá detener y qué protege (llamadas salientes,
entrantes o ambas). Estas dos elecciones y la hora de salida resultante se guardan solo como
preferencias locales en el DataStore privado de la app, junto al vencimiento del Zen. No
contienen datos personales, nunca se transmiten y no piden ningún permiso, rol ni servicio
nuevo. Desinstalar la app sigue siendo posible; el diálogo lo indica.

## 3. Lo que la aplicación no hace

- **Ninguna conexión de red.** La aplicación no declara el permiso `INTERNET` y no incluye ningún
  cliente HTTP.
- **Ninguna cuenta.** Sin registro, sin correo electrónico, sin identificador.
- **Sin analítica, sin informes de fallos, sin SDK publicitario.**
- **Ningún intercambio con terceros.** Ningún dato se vende, se alquila ni se transmite.
- **Sin publicidad, sin perfilado.**
- **Ningún acceso** a tus SMS, tu ubicación, tu micrófono ni tu cámara. Desde la 1.9.0, la
  agenda se consulta **solo en memoria** si activas el filtrado de llamadas entrantes, como se
  explica arriba; no se copia ni se envía nada.

## 4. Permisos solicitados y motivos

| Permiso | Motivo |
|---|---|
| Rol **Redirección de llamadas** (Telecom) | Interceptar la llamada saliente para mostrar la pantalla de pausa |
| Rol **Filtrado de llamadas** (Telecom) *(1.9.0, opcional)* | Decidir, mientras suena, si se rechaza una llamada entrante con el modo Zen activo. Se pide solo desde la tarjeta *Llamadas entrantes* |
| `READ_CONTACTS` *(1.9.0, opcional)* | Permitir que Android entregue al servicio de filtrado las llamadas de contactos guardados. Uso en memoria, solo durante la llamada; la agenda nunca se copia, guarda ni transmite |
| `ANSWER_PHONE_CALLS` *(opcional)* | Colgar automáticamente a los 3 minutos una llamada a un contacto autorizado. Si se rechaza, el bloqueo y el temporizador siguen funcionando; solo se pierde el colgado automático |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Mostrar la pantalla de pausa sobre la pantalla de llamada o de bloqueo |
| `POST_NOTIFICATIONS` / `VIBRATE` | Aviso de bloqueo y respuestas hápticas |
| `RECEIVE_BOOT_COMPLETED` | Reactivar la protección tras un reinicio |
| `SCHEDULE_EXACT_ALARM` | Despertar la app al inicio y al final de tus franjas para restablecer el sonido, solo si activaste *Silencio durante la pausa*. Si Android deniega las alarmas exactas, un aviso lo explica y abre el ajuste del sistema |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Mostrar puntualmente la pantalla de pausa y el temporizador de llamada — sin servicio permanente en segundo plano |
| `ACCESS_NOTIFICATION_POLICY` (acceso a No molestar) | Activar *No molestar - solo prioridad* durante tus franjas, **solo si activas esa opción**. El modo de sonido anterior se restablece después |

Cada permiso puede retirarse desde los ajustes de Android. Retirar el rol de Redirección de
llamadas desactiva la protección: es voluntario, la aplicación no puede impedirlo. El permiso de
colgado es opcional y puede rechazarse o retirarse sin afectar al bloqueo; solo se pierde el fin
automático de la llamada. Retirar el rol de Filtrado de llamadas o `READ_CONTACTS` desactiva
únicamente el filtrado entrante: el bloqueo saliente, el modo Zen, las franjas y los contactos de
confianza siguen funcionando.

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

[English](#privacy-policy--instant-pause) · [Español](#política-de-privacidad--instant-pause) · **Français** · [简体中文](#zh) · [हिन्दी](#hi)

**Dernière mise à jour : 24 décembre 2026**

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

Vous choisissez un contact avec le **sélecteur de contacts d'Android** : seule la fiche que vous
avez explicitement désignée est enregistrée localement. Jusqu'à la 1.8.0 incluse, l'application
ne demandait jamais `READ_CONTACTS`.

Depuis la **1.9.0**, si vous activez *Appels entrants — contacts autorisés seulement* dans le
mode Zen, l'application demande `READ_CONTACTS` (et le rôle **Filtrage des appels**, plus bas).
C'est une contrainte d'Android : les appels provenant de numéros enregistrés dans le carnet ne
sont pas soumis à une application de filtrage sans cette permission. La vérification se fait
**en mémoire, au moment de l'appel entrant**, pour savoir si l'appelant fait partie de vos
contacts. L'application ne copie, n'indexe, ne stocke ni ne transmet votre carnet, et n'ajoute
aucune donnée de contact aux tables locales ci-dessus. Refuser la permission ne change rien au
reste : seuls les appels des contacts enregistrés ne peuvent plus être filtrés.

### L'identifiant d'appel

Pour décider si un appel doit être intercepté, l'application reçoit de la part d'Android le numéro
composé, au moment de l'appel, via le rôle **Redirection d'appels** que vous avez accordé. Ce
numéro est analysé en mémoire, puis conservé dans le journal local décrit ci-dessus. Il n'est
transmis à personne.

Avec le rôle **Filtrage des appels** (1.9.0, facultatif), Android transmet aussi le numéro de
l'appelant pendant la sonnerie. Mêmes règles : analysé en mémoire et, uniquement si l'appel est
effectivement rejeté, inscrit dans le journal local des blocages. Les numéros d'urgence et vos
trois contacts de confiance passent toujours.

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

### Engagement Zen (1.9.0)

Au démarrage d'un Zen, vous pouvez choisir quand il sera possible de l'arrêter et ce qu'il
protège (appels sortants, appels entrants, ou les deux). Ces deux choix et l'heure de sortie
qui en découle sont stockés uniquement comme préférences locales dans le DataStore privé de
l'application, aux côtés de l'échéance Zen. Ils ne contiennent aucune donnée personnelle, ne
sont jamais transmis et ne demandent aucune permission, aucun rôle ni aucun service nouveau.
La désinstallation reste possible ; le dialogue l'indique.

## 3. Ce que l'application ne fait pas

- **Aucune connexion réseau.** L'application ne déclare pas la permission `INTERNET` et n'embarque
  aucun client HTTP.
- **Aucun compte.** Pas d'inscription, pas d'e-mail, pas d'identifiant.
- **Aucun analytics, aucun rapport de crash, aucun SDK publicitaire.**
- **Aucun partage avec un tiers.** Aucune donnée n'est vendue, louée ni transmise.
- **Aucune publicité, aucun profilage.**
- **Aucun accès** à vos SMS, votre position, votre micro ou votre caméra. Depuis la 1.9.0, le
  carnet d'adresses est consulté **en mémoire uniquement** si vous activez le filtrage des appels
  entrants, comme expliqué ci-dessus ; rien n'en est copié ni envoyé.

## 4. Permissions demandées et raisons

| Permission | Pourquoi |
|---|---|
| Rôle **Redirection d'appels** (Telecom) | Intercepter l'appel sortant pour afficher l'écran de pause |
| Rôle **Filtrage des appels** (Telecom) *(1.9.0, facultatif)* | Décider, pendant la sonnerie, du rejet d'un appel entrant lorsque le mode Zen est actif. Demandé uniquement depuis la carte *Appels entrants* |
| `READ_CONTACTS` *(1.9.0, facultative)* | Permettre à Android de soumettre au service de filtrage les appels des numéros enregistrés. Utilisée en mémoire, pendant l'appel uniquement ; le carnet n'est jamais copié, stocké ni transmis |
| `ANSWER_PHONE_CALLS` *(facultative)* | Raccrocher automatiquement à 3 minutes un appel vers un contact autorisé. Refusée, le blocage et le minuteur fonctionnent toujours ; seule la coupure automatique est désactivée |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | Afficher l'écran de pause par-dessus l'écran d'appel ou de verrouillage |
| `POST_NOTIFICATIONS` / `VIBRATE` | Alerte de blocage et retours haptiques |
| `RECEIVE_BOOT_COMPLETED` | Réactiver la protection après un redémarrage |
| `SCHEDULE_EXACT_ALARM` | Réveiller l'application au début et à la fin de vos plages pour rétablir le son, uniquement si vous activez *Silence pendant la pause*. Si Android refuse les alarmes exactes, un bandeau l'explique et ouvre le réglage système |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Afficher ponctuellement l'écran de pause et le minuteur d'appel — aucun service permanent en arrière-plan |
| `ACCESS_NOTIFICATION_POLICY` (accès « Ne pas déranger ») | Activer *Ne pas déranger - prioritaires uniquement* pendant vos plages, **uniquement si vous activez cette option**. Le mode sonore d'avant la plage est rétabli ensuite |

Chaque permission peut être retirée depuis les réglages Android. Retirer le rôle Redirection
d'appels désactive la protection elle-même : c'est volontaire, l'application ne peut pas vous en
empêcher. La permission de raccrochage est facultative : la refuser ou la retirer ne change rien au
blocage, seule la coupure automatique de l'appel est perdue. Retirer le rôle Filtrage des appels
ou `READ_CONTACTS` ne désactive que le filtrage entrant : blocage sortant, mode Zen, plages et
contacts de confiance continuent de fonctionner.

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

---

<a id="zh"></a>

# 隐私政策 — Instant Pause

[English](#privacy-policy--instant-pause) · [Español](#política-de-privacidad--instant-pause) · [Français](#politique-de-confidentialité--instant-pause) · **简体中文** · [हिन्दी](#hi)

**最后更新：2026 年 12 月 24 日**

Instant Pause（`com.instantpause.app`）是一款帮助你抵抗冲动通话的 Android 应用。本政策以平实的语言说明应用使用了哪些数据，以及不会用这些数据做什么。

## 一句话概括

**Instant Pause 不收集任何数据，不发送任何内容，也没有网络访问权限。** 应用所知道的一切都保存在你手机的私有存储中。

## 1. 数据控制者

本应用的发布者是 **JANEDOUBY**（Instant Pause 项目，原名 CoolDown）。

联系方式：**janedouby@gmail.com** — 或通过公开渠道报告问题：<https://github.com/AJANEDOUBY/instant-pause-privacy/issues>

由于没有任何数据被传输给发布者，因此不存在可供查阅的处理活动记录：本应用没有服务器。

## 2. 处理的数据（仅在你的设备上）

应用在本地存储其运行所需的信息：

| 数据 | 用途 | 存储方式 |
|---|---|---|
| 代码 | 在削弱保护前确认确实是你本人 | 加盐 PBKDF2 哈希（代码**从不**以明文存储） |
| 时段 | 判断何时拦截通话 | 私有 Room 数据库（`cooldown.db`） |
| 允许的联系人 | 允许特定通话接通，并在 3 分钟后挂断 | 姓名、国际号码、显示号码、地区 |
| 拦截日志 | 向你展示被拦截的通话 | 号码、时间戳、原因 — **90 天后自动清除** |
| 设置 | 保护状态、Zen 模式、偏好设置 | 私有 DataStore（`cooldown_prefs`） |

这些数据保存在应用的**私有目录**中；在未取得 root 权限的设备上，其他应用无法读取。

### 允许的联系人

你通过 **Android 联系人选择器**挑选联系人，只有你明确选中的那一条记录会保存在本地。截至 1.8.0，应用从未申请过 `READ_CONTACTS`。

自 **1.9.0** 起，如果你在 Zen 模式中打开*来电 —— 仅限已存联系人*，应用会申请 `READ_CONTACTS`（以及**通话筛选**角色，见下文）。这是 Android 的限制：只有获得该权限，Android 才会把已保存在通讯录中的号码的来电交给筛选应用。检查**在来电时于内存中进行**，以判断来电者是否是你的联系人之一。应用不会复制、索引、存储或传输你的通讯录，也不会向上述本地数据表添加任何联系人数据。拒绝该权限不会影响应用的其他功能；只是无法按已存联系人过滤来电。

### 通话标识

为了判断某次通话是否应被拦截，应用会在通话发生时，通过你授予的**通话重定向**角色，从 Android 获取被拨打的号码。该号码在内存中分析，随后保存在上述本地日志中。它不会被传输给任何人。

使用**通话筛选**角色（1.9.0，可选）时，Android 还会在响铃期间把来电者的号码交给应用。规则相同：在内存中分析，并且仅在通话实际被拒绝时才写入本地拦截日志。紧急号码和你的三位信任联系人始终会被放行。

### 静音模式

如果你开启**暂停期间静音**，应用会在你的时段内将手机切换为*勿扰 — 仅优先事项*，并记住切换前的确切设置，以便之后恢复。优先联系人、重复来电或消息应用是否会通知你，完全取决于你自己的 Android 勿扰设置。此前的设置值保存在本地，即应用的私有设置中，绝不会被传输。如果你在时段期间自行更改了声音模式，应用会退让，不会重新应用自己的设置。如果你在时段生效期间卸载应用或撤销勿扰访问权限，Android 会保持*勿扰*处于开启状态，直到你在手机的快捷设置中手动关闭。

应用不会覆盖这些规则，也不承诺某个特定应用一定会被拦截。该权限仅授予对勿扰模式的访问权 — 应用从不读取你的通知内容。

### 后台运行

自 1.8.0 版本起，应用**不运行任何常驻后台服务，也没有 watchdog**。重启之后，或在时段开始和结束时，Android 的精确闹钟和开机接收器只会短暂唤醒应用以恢复声音模式；在这些时刻之间没有任何东西在运行。

### Zen 承诺（1.9.0）

在开始 Zen 时段时，你可以选择何时可以停止它以及它保护什么（外拨通话、来电，或两者）。这两个选择以及由此产生的退出时间仅作为本地偏好保存在应用的私有 DataStore 中，与 Zen 截止时间一同存储。它们不包含任何个人数据，绝不会被传输，也不需要任何新的权限、角色或服务。卸载应用仍然可行；对话框也会说明这一点。

## 3. 应用不会做的事

- **没有网络连接。** 应用不声明 `INTERNET` 权限，也不内置任何 HTTP 客户端。
- **没有账号。** 无需注册，不收集邮箱地址，不使用标识符。
- **没有分析、没有崩溃报告、没有广告 SDK。**
- **不与第三方共享。** 任何数据都不会被出售、出租或传输。
- **没有广告，没有用户画像。**
- **不访问**你的短信、位置、麦克风或相机。自 1.9.0 起，仅当你主动开启来电过滤时，通讯录才会**仅在内存中**被查询，如上所述；其中的任何内容都不会被复制或发送到任何地方。

## 4. 申请的权限及原因

| 权限 | 原因 |
|---|---|
| **通话重定向**角色（Telecom） | 拦截外拨通话以显示暂停界面 |
| **通话筛选**角色（Telecom）*（1.9.0，可选）* | 在响铃期间决定 Zen 模式生效时是否拒绝来电。仅从*来电*卡片请求 |
| `READ_CONTACTS` *（1.9.0，可选）* | 让 Android 将来自已存联系人的来电交给筛选服务。仅在通话时于内存中使用；通讯录绝不会被复制、存储或传输 |
| `ANSWER_PHONE_CALLS` *（可选）* | 对允许的联系人，在 3 分钟时自动挂断。若拒绝，拦截和计时器仍然有效；只是自动挂断被关闭 |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | 在通话界面或锁屏之上显示暂停界面 |
| `POST_NOTIFICATIONS` / `VIBRATE` | 拦截提醒与触觉反馈 |
| `RECEIVE_BOOT_COMPLETED` | 重启后重新启用保护 |
| `SCHEDULE_EXACT_ALARM` | 在你的时段开始和结束时唤醒应用以恢复声音，仅在你启用*暂停期间静音*时使用。如果 Android 拒绝精确闹钟，应用内提示会说明原因并打开系统设置 |
| `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_SPECIAL_USE` | 短暂显示暂停界面和通话计时器 — 没有常驻后台服务 |
| `ACCESS_NOTIFICATION_POLICY`（勿扰访问） | 在你的时段期间切换到*勿扰 — 仅优先事项*，**仅在你开启该选项时**。时段之前设置的声音模式会在之后恢复 |

每项权限都可以在 Android 设置中撤销。移除通话重定向角色会使保护本身失效：这是有意为之，应用无法阻止。可选的挂断权限可以被拒绝或移除，而不影响拦截；只是失去自动结束通话的功能。移除通话筛选角色或 `READ_CONTACTS` 只会禁用来电过滤 —— 外拨拦截、Zen 模式、时段和信任圈继续正常工作。

## 5. 保留期限

- 时段、联系人和设置：**直到应用被卸载**。
- 拦截日志：最长 **90 天**，自动清除。
- 代码：哈希将保留至被更改或应用被卸载。
- 如果你在**时段生效期间**卸载应用，Android 可能会保持勿扰过滤器开启：请在*设置 → 声音 → 勿扰*（或*通知 → 勿扰*，取决于你的 Android 版本）中将其关闭。应用一旦被卸载，就无法再执行此操作。

## 6. 你的权利（GDPR）

你享有访问、更正、删除、限制处理和反对的权利。由于没有任何数据被传输给发布者，这些权利**直接在应用内**行使：

- **访问与更正**：时段、联系人和设置可在应用中查看和编辑（需输入代码）。
- **删除**：卸载应用，或在*设置 → 应用 → Instant Pause → 存储*中清除其数据。一切都会随私有存储一起消失。

法律依据：履行你请求的服务（GDPR 第 6(1)(b) 条）。没有你的操作，就不会进行任何处理。

## 7. 安全

代码以带随机盐的 PBKDF2 哈希保存，并使用恒定时间比较。数据位于 Android 沙盒中。应用不包含任何 API 密钥、任何服务器密钥，因此没有可被远程窃取的内容。

## 8. 儿童

本应用不面向 13 岁以下儿童，也不收集他们的任何数据。

## 9. 变更

本政策的任何变更都将在此地址发布，并在文档顶部注明日期。如果未来版本引入了数据处理（例如可选的同步功能），将会在启用前明确说明。

---

<a id="hi"></a>

# गोपनीयता नीति — Instant Pause

[English](#privacy-policy--instant-pause) · [Español](#política-de-privacidad--instant-pause) · [Français](#politique-de-confidentialité--instant-pause) · [简体中文](#zh) · **हिन्दी**

**अंतिम अद्यतन: 24 दिसंबर 2026**

Instant Pause (`com.instantpause.app`) एक Android ऐप है जो आपको आवेगपूर्ण कॉलों का विरोध करने में मदद करता है। यह नीति सरल भाषा में बताती है कि ऐप कौन-सा डेटा उपयोग करता है और उसके साथ क्या नहीं करता।

## एक वाक्य में

**Instant Pause कुछ भी एकत्र नहीं करता, कुछ भी नहीं भेजता और इसकी इंटरनेट पहुँच नहीं है।** ऐप जो भी जानता है, वह आपके फ़ोन की निजी स्टोरेज में ही रहता है।

## 1. डेटा नियंत्रक

ऐप का प्रकाशक **JANEDOUBY** है (Instant Pause परियोजना, पूर्व नाम CoolDown)।

संपर्क: **janedouby@gmail.com** — या सार्वजनिक रूप से रिपोर्ट करने के लिए: <https://github.com/AJANEDOUBY/instant-pause-privacy/issues>

चूँकि कोई भी डेटा प्रकाशक को नहीं भेजा जाता, इसलिए देखने के लिए कोई प्रोसेसिंग रजिस्टर नहीं है: इस ऐप का कोई सर्वर नहीं है।

## 2. संसाधित डेटा, और केवल आपके डिवाइस पर

ऐप काम करने के लिए आवश्यक जानकारी स्थानीय रूप से संग्रहीत करता है:

| डेटा | उद्देश्य | संग्रहण |
|---|---|---|
| सुरक्षा कोड | सुरक्षा कम करने से पहले पुष्टि करना कि यह वास्तव में आप हैं | नमक मिला हुआ PBKDF2 हैश (कोड **कभी** सादे पाठ में संग्रहीत नहीं होता) |
| समय-अवधि | यह जानना कि कॉल कब रोकनी है | निजी Room डेटाबेस (`cooldown.db`) |
| अनुमत संपर्क | कुछ कॉलों को जाने देना, 3 मिनट पर काट देना | नाम, अंतरराष्ट्रीय नंबर, प्रदर्शित नंबर, क्षेत्र |
| ब्लॉक लॉग | आपको रोकी गई कॉल दिखाना | नंबर, समय-चिह्न, कारण — **90 दिनों बाद स्वतः हटा दिया जाता है** |
| सेटिंग्स | सुरक्षा स्थिति, Zen मोड, प्राथमिकताएँ | निजी DataStore (`cooldown_prefs`) |

यह डेटा ऐप की **निजी निर्देशिका** में संग्रहीत होता है, जिसे गैर-रूटेड डिवाइस पर अन्य ऐप नहीं पढ़ सकते।

### अनुमत संपर्क

आप **Android संपर्क चयनकर्ता** से संपर्क चुनते हैं, और केवल आपकी स्पष्ट रूप से चुनी गई प्रविष्टि स्थानीय रूप से संग्रहीत होती है। 1.8.0 सहित तक ऐप ने कभी `READ_CONTACTS` अनुमति नहीं माँगी।

**1.9.0** से, यदि आप Zen मोड में *इनकमिंग कॉल — केवल संपर्क* चालू करते हैं, तो ऐप `READ_CONTACTS` (और **कॉल स्क्रीनिंग** रोल, नीचे देखें) माँगता है। यह Android की बाध्यता है: पता पुस्तिका में पहले से सहेजे गए नंबरों की कॉल किसी स्क्रीनिंग ऐप को तब तक नहीं सौंपी जातीं जब तक उसके पास यह अनुमति न हो। जाँच **इनकमिंग कॉल के समय मेमोरी में** होती है, यह तय करने के लिए कि कॉल करने वाला आपके संपर्कों में है या नहीं। ऐप पता पुस्तिका को कॉपी, इंडेक्स, संग्रहीत या प्रसारित नहीं करता, और ऊपर दी गई स्थानीय तालिकाओं में कोई संपर्क डेटा नहीं जोड़ा जाता। अनुमति अस्वीकार करने पर ऐप का बाकी हिस्सा काम करता रहता है; केवल सहेजे गए संपर्कों की कॉल फ़िल्टर नहीं हो सकतीं।

### कॉल पहचानकर्ता

यह तय करने के लिए कि किसी कॉल को रोका जाना चाहिए या नहीं, ऐप को कॉल के समय, आपके द्वारा दिए गए **कॉल रीडायरेक्शन** रोल के माध्यम से Android से डायल किया गया नंबर मिलता है। वह नंबर मेमोरी में विश्लेषित होता है, फिर ऊपर वर्णित स्थानीय लॉग में रखा जाता है। यह किसी को भी नहीं भेजा जाता।

**कॉल स्क्रीनिंग** रोल (1.9.0, वैकल्पिक) के साथ, Android रिंगिंग के दौरान इनकमिंग कॉल करने वाले का नंबर भी सौंपता है। वही नियम लागू होते हैं: मेमोरी में विश्लेषण, और — केवल जब कॉल वास्तव में अस्वीकार की जाए — स्थानीय ब्लॉक लॉग में दर्ज। आपातकालीन नंबर और आपके तीन विश्वास संपर्क हमेशा जाने दिए जाते हैं।

### साइलेंट मोड

यदि आप **पॉज़ के दौरान मौन** सक्षम करते हैं, तो ऐप आपकी अवधि के दौरान फ़ोन को *परेशान न करें - केवल प्राथमिक* में बदल देता है, और पहले से लागू सटीक सेटिंग याद रखता है ताकि बाद में उसे बहाल कर सके। प्राथमिक कॉल, बार-बार कॉल करने वाले या मैसेजिंग ऐप आपको सूचित करेंगे या नहीं, यह पूरी तरह आपकी अपनी Android परेशान न करें सेटिंग्स पर निर्भर करता है। वह पिछला मान स्थानीय रूप से, ऐप की निजी सेटिंग्स में संग्रहीत होता है और कभी नहीं भेजा जाता। यदि आप अवधि के दौरान स्वयं साउंड मोड बदलते हैं, तो ऐप पीछे हट जाता है और अपना सेट फिर से लागू नहीं करता। यदि आप अवधि सक्रिय रहते हुए ऐप अनइंस्टॉल करते हैं या परेशान न करें पहुँच रद्द करते हैं, तो Android *परेशान न करें* को तब तक सक्षम रखता है जब तक आप अपने फ़ोन की त्वरित सेटिंग्स में इसे मैन्युअल रूप से बंद नहीं करते।

ऐप उन नियमों को ओवरराइड नहीं करता और यह वादा नहीं करता कि कोई विशेष ऐप अवरुद्ध होगा। यह अनुमति केवल परेशान न करें मोड तक पहुँच देती है — ऐप कभी भी आपकी सूचनाओं की सामग्री नहीं पढ़ता।

### पृष्ठभूमि में संचालन

संस्करण 1.8.0 से, ऐप **कोई स्थायी पृष्ठभूमि सेवा और कोई वॉचडॉग नहीं चलाता**। रीबूट के बाद, या अवधि के आरंभ और अंत में, Android का सटीक अलार्म और बूट रिसीवर ऐप को केवल इतनी देर जगाते हैं कि साउंड मोड बहाल हो सके; उन क्षणों के बीच कुछ भी नहीं चलता।

### Zen प्रतिबद्धता (1.9.0)

Zen अवधि के आरंभ में आप चुन सकते हैं कि इसे कब रोका जा सकेगा और यह क्या सुरक्षित करेगा (आउटगोइंग कॉल, इनकमिंग कॉल, या दोनों)। ये दोनों विकल्प, और परिणामी निकास समय, केवल ऐप के निजी DataStore में स्थानीय प्राथमिकताओं के रूप में Zen समय-सीमा के साथ संग्रहीत होते हैं। इनमें कोई व्यक्तिगत डेटा नहीं है, ये कभी प्रसारित नहीं होते, और कोई नई अनुमति, रोल या सेवा नहीं माँगते। ऐप अनइंस्टॉल करना अब भी संभव है; डायलॉग यह बताता है।

## 3. ऐप क्या नहीं करता

- **कोई नेटवर्क कनेक्शन नहीं।** ऐप `INTERNET` अनुमति घोषित नहीं करता और कोई HTTP क्लाइंट शामिल नहीं करता।
- **कोई खाता नहीं।** कोई साइन-अप नहीं, कोई ईमेल पता नहीं, कोई पहचानकर्ता नहीं।
- **कोई एनालिटिक्स नहीं, कोई क्रैश रिपोर्टिंग नहीं, कोई विज्ञापन SDK नहीं।**
- **तृतीय पक्षों के साथ कोई साझाकरण नहीं।** कोई डेटा बेचा, किराए पर दिया या भेजा नहीं जाता।
- **कोई विज्ञापन नहीं, कोई प्रोफाइलिंग नहीं।**
- आपके SMS, स्थान, माइक्रोफ़ोन या कैमरा तक **कोई पहुँच नहीं**। 1.9.0 से, पता पुस्तिका केवल तब, जब आप इनकमिंग-कॉल फ़िल्टरिंग चुनते हैं, **केवल मेमोरी में** देखी जाती है, जैसा ऊपर बताया गया है; उससे कुछ भी कॉपी या कहीं भेजा नहीं जाता।

## 4. माँगी गई अनुमतियाँ और क्यों

| अनुमति | क्यों |
|---|---|
| **कॉल रीडायरेक्शन** रोल (Telecom) | पॉज़ स्क्रीन दिखाने के लिए आउटगोइंग कॉल को रोकना |
| **कॉल स्क्रीनिंग** रोल (Telecom) *(1.9.0, वैकल्पिक)* | रिंगिंग के दौरान तय करना कि Zen मोड सक्रिय रहने पर इनकमिंग कॉल अस्वीकार की जाए या नहीं। केवल *इनकमिंग कॉल* कार्ड से माँगा जाता है |
| `READ_CONTACTS` *(1.9.0, वैकल्पिक)* | Android को सहेजे गए संपर्कों की कॉल स्क्रीनिंग सेवा को सौंपने देना। केवल कॉल के समय मेमोरी में उपयोग; पता पुस्तिका कभी कॉपी, संग्रहीत या प्रसारित नहीं की जाती |
| `ANSWER_PHONE_CALLS` *(वैकल्पिक)* | अनुमत संपर्क को 3 मिनट पर स्वतः काट देना। यदि अस्वीकार किया जाए, तो ब्लॉकिंग और टाइमर अभी भी काम करते हैं; केवल स्वतः कटाई बंद रहती है |
| `SYSTEM_ALERT_WINDOW` / `USE_FULL_SCREEN_INTENT` | कॉल स्क्रीन या लॉक स्क्रीन के ऊपर पॉज़ स्क्रीन दिखाना |
| `POST_NOTIFICATIONS` / `VIBRATE` | ब्लॉक अलर्ट और हैप्टिक फ़ीडबैक |
| `RECEIVE_BOOT_COMPLETED` | रीबूट के बाद सुरक्षा फिर से सक्षम करना |
| `SCHEDULE_EXACT_ALARM` | साउंड बहाल करने के लिए आपकी अवधि के आरंभ और अंत में ऐप को जगाना, केवल यदि आपने *पॉज़ के दौरान मौन* सक्षम किया है। यदि Android सटीक अलार्म अस्वीकार करता है, तो बैनर इसकी जानकारी देता है और सिस्टम सेटिंग खोलता है |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | संक्षेप में पॉज़ स्क्रीन और कॉल टाइमर दिखाना — कोई स्थायी पृष्ठभूमि सेवा नहीं |
| `ACCESS_NOTIFICATION_POLICY` (परेशान न करें पहुँच) | आपकी अवधि के दौरान *परेशान न करें - केवल प्राथमिक* पर स्विच करना, **केवल यदि आप वह विकल्प चालू करते हैं**। अवधि से पहले सेट किया गया साउंड मोड बाद में बहाल किया जाता है |

प्रत्येक अनुमति Android सेटिंग्स में रद्द की जा सकती है। कॉल रीडायरेक्शन रोल हटाने से सुरक्षा ही अक्षम हो जाती है: यह जानबूझकर है, ऐप इसे रोक नहीं सकता। वैकल्पिक कटाई अनुमति को ब्लॉकिंग को प्रभावित किए बिना अस्वीकार या हटाया जा सकता है; केवल कॉल का स्वतः अंत खो जाता है। कॉल स्क्रीनिंग रोल या `READ_CONTACTS` हटाने से केवल इनकमिंग-कॉल फ़िल्टरिंग अक्षम होती है — आउटगोइंग ब्लॉकिंग, Zen मोड, समय-अवधियाँ और विश्वास मंडल काम करते रहते हैं।

## 5. प्रतिधारण

- अवधि, संपर्क और सेटिंग्स: **जब तक ऐप अनइंस्टॉल न हो**।
- ब्लॉक लॉग: अधिकतम **90 दिन**, स्वतः हटा दिया जाता है।
- सुरक्षा कोड: हैश तब तक रखा जाता है जब तक इसे बदला न जाए या ऐप अनइंस्टॉल न हो।
- यदि आप **अवधि सक्रिय रहते हुए** ऐप अनइंस्टॉल करते हैं, तो Android परेशान न करें फ़िल्टर चालू रख सकता है: इसे *सेटिंग्स → साउंड → परेशान न करें* (या *सूचनाएँ → परेशान न करें*, आपके Android संस्करण के अनुसार) में बंद करें। ऐप के जाने के बाद वह इसे नहीं कर सकता।

## 6. आपके अधिकार (GDPR)

आपको पहुँच, सुधार, मिटाने, प्रतिबंधित करने और आपत्ति करने का अधिकार है। चूँकि कोई डेटा प्रकाशक को नहीं भेजा जाता, इन अधिकारों का प्रयोग **सीधे ऐप में** किया जाता है:

- **पहुँच और सुधार**: अवधि, संपर्क और सेटिंग्स ऐप में दिखाई और संपादित की जा सकती हैं (कोड के साथ)।
- **मिटाना**: ऐप अनइंस्टॉल करें, या *सेटिंग्स → ऐप → Instant Pause → स्टोरेज* से उसका डेटा साफ़ करें। निजी स्टोरेज के साथ सब कुछ गायब हो जाता है।

कानूनी आधार: आपके द्वारा अनुरोधित सेवा का निष्पादन (GDPR अनुच्छेद 6(1)(b))। आपकी कार्रवाई के बिना कोई प्रसंस्करण नहीं होता।

## 7. सुरक्षा

कोड यादृच्छिक नमक के साथ PBKDF2 हैश के रूप में रखा जाता है और स्थिर-समय तुलना का उपयोग किया जाता है। डेटा Android सैंडबॉक्स में रहता है। ऐप में कोई API कुंजी, कोई सर्वर रहस्य नहीं है, इसलिए दूर से चुराने के लिए कुछ भी नहीं है।

## 8. बच्चे

यह ऐप 13 वर्ष से कम उम्र के बच्चों के लिए नहीं है और उनके बारे में कोई डेटा एकत्र नहीं करता।

## 9. परिवर्तन

इस नीति में कोई भी परिवर्तन इसी पते पर प्रकाशित किया जाएगा और दस्तावेज़ के शीर्ष पर तिथि अंकित होगी। यदि भविष्य का कोई संस्करण डेटा प्रसंस्करण पेश करता है (उदाहरण के लिए वैकल्पिक सिंक्रोनाइज़ेशन), तो सक्रिय करने से पहले उसे स्पष्ट रूप से बताया जाएगा।

