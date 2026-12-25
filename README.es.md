# Instant Pause

[English](README.md) · **Español** · [Français](README.fr.md) · [简体中文](README.zh.md) · [हिन्दी](README.hi.md)

> ✅ **Google Play:** Instant Pause está **disponible en Google Play** desde el
> **11 de diciembre de 2026** — versión **1.8.0** (versionCode 19), 178 países:
> **https://play.google.com/store/apps/details?id=com.instantpause.app**. El APK firmado
> sigue disponible abajo.

> **Nombre anterior: CoolDown.** Desde la versión **1.4.0**, el identificador de la
> aplicación es `com.instantpause.app`: `com.cooldown.app` y `com.cooldown` ya estaban
> ocupados en Google Play. Por lo tanto, Android considera la 1.4.0 como una
> **aplicación diferente** — los datos de la versión anterior no se conservan. Solo los
> nombres de clases internas (`CoolDown*`) mantienen la denominación antigua.

> **Espera a mañana antes de llamar.**

Instant Pause es una aplicación Android de código abierto que te ayuda a **resistir las
llamadas impulsivas**. Durante las franjas horarias que definas, cada llamada saliente se
intercepta y se sustituye por una **pantalla de pausa sensorial**: respirar, calmarse y
luego decidir.

Cerrar la pantalla de pausa no realiza la llamada. Las llamadas siguen bloqueadas hasta que
termine el horario protegido; vuelve a intentarlo después. No se puede reanudar la llamada
interceptada desde esa pantalla.

Sin bloqueo de emergencia, sin vigilancia, sin servidor: todo se queda en tu teléfono.

La interfaz está disponible en **inglés (por defecto), español, francés, chino simplificado e
hindi**. El idioma se elige en la app — **pestaña Seguridad › Idioma de la aplicación**
(Android 13 o superior) — o en **Ajustes › Aplicaciones › Instant Pause › Idioma**; si no, la
app sigue el idioma del teléfono.

> **Versiones actuales.** Google Play distribuye la **1.8.0** (`versionCode 19`). La
> **1.9.2** (`versionCode 22`, `1.9.2`) está disponible en GitHub Releases. Añade las dos
> tarjetas Zen, el filtrado opcional de llamadas entrantes y el plazo y alcance del Zen
> descritos más abajo, además del aviso de alarmas exactas y la indicación de batería
> corregida en los cinco idiomas.

---

## Contenido

- [El concepto](#el-concepto)
- [Funcionalidades](#funcionalidades)
- [Bloqueo de protección](#bloqueo-de-protección)
- [Cómo funciona](#cómo-funciona)
- [Arquitectura](#arquitectura)
- [Stack técnico](#stack-técnico)
- [Instalación](#instalación)
- [Google Play](#google-play)
- [Compilación](#compilación)
- [Pruebas](#pruebas)
- [Permisos](#permisos)
- [Límites conocidos](#límites-conocidos)
- [Hoja de ruta](#hoja-de-ruta)
- [Privacidad](#privacidad)

---

## El concepto

Muchas llamadas se hacen en un momento de ira, cansancio o impulsividad — y se lamentan
diez minutos después. Instant Pause no elimina la posibilidad de llamar: **introduce un
retraso consciente** entre el impulso y la acción.

Tres mecanismos, todos bajo tu control:

| Mecanismo | Efecto |
|---|---|
| **Franjas horarias** | Recurrentes, por día de la semana (p. ej. 22:00 → 07:00) |
| **Modo Zen** | Bloqueo puntual de 4 a 12 horas, activado con un toque |
| **Lista blanca** | Contactos siempre accesibles, incluso durante una franja activa |

Los **números de emergencia** (112, 15, 17, 18, 19…) **nunca** se bloquean.

---

## Funcionalidades

### 🕐 Franjas de protección
- Franjas recurrentes en uno o varios días de la semana.
- **Cruce de medianoche** gestionado de forma nativa (22:00 → 07:00 cubre la mañana
  siguiente, teniendo en cuenta el día de inicio).
- Límite inicial incluido, límite final excluido.
- Activación / desactivación instantánea con un interruptor.

### 🧘 Modo Zen
Un botón «¿Necesitas una pausa ahora?» activa una protección inmediata de **4, 6, 8, 10 o
12 horas**, sin crear una franja permanente. Acortarlo o detenerlo exige el código;
iniciarlo o prolongarlo es libre.

### 🔇 Silencio durante la pausa (opcional)
Desactivado por defecto. Una vez concedido el **acceso a No molestar** en la pestaña
Seguridad, Instant Pause también silencia los **tonos de WhatsApp, Signal y Telegram**
durante una franja o un modo Zen, y restablece el ajuste de sonido anterior al terminar.
- **Las llamadas de emergencia y las alarmas nunca se silencian**: Android siempre las deja
  pasar.
- Si desactivas No molestar a mano durante una franja, la app **no** lo vuelve a activar
  antes de que termine: se respeta tu decisión.
- Si se retira el acceso, la app lo dice en lugar de disimularlo.

### 📵 Dos tarjetas Zen y llamadas entrantes (1.9.0, opcional)

La 1.9.0 separa la pantalla Zen en **dos tarjetas distintas** que comparten el mismo
vencimiento, el mismo propietario de *No molestar* y la misma alarma de transición:

| Tarjeta | Significado |
|---|---|
| **Modo Zen — prefiero esperar antes de llamar** | Bloquea tus propias llamadas salientes (comportamiento histórico) |
| **Llamadas entrantes: solo contactos** | Rechaza las llamadas entrantes mientras corre el plazo Zen |

La segunda tarjeta pide dos cosas, solo al pulsarla, nunca al iniciar la app:

- el rol **Filtrado de llamadas** (`ROLE_CALL_SCREENING`, `BIND_SCREENING_SERVICE`): Android
  enlaza `ZenCallScreeningService` mientras suena para dejar pasar o rechazar la llamada;
- **`READ_CONTACTS`**: Android no entrega a una app de filtrado las llamadas de números
  guardados en la agenda sin ese permiso. La búsqueda se hace en memoria durante la llamada;
  la agenda nunca se copia, indexa, guarda ni transmite.

Ambos son opcionales y revocables. Sin ellos, la primera tarjeta y todo lo demás siguen
funcionando. Los números de emergencia y los tres contactos de confianza pasan siempre
(fail-open ante error o duda), y una llamada entrante rechazada se anota en el registro local
de bloqueos. Durante el Zen, Android pone *No molestar* en `PRIORITY`: que el tile esté
encendido es normal; la app restablece el filtro anterior al vencer el plazo.

### 🔒 Compromiso y alcance del Zen (1.9.0)

Pulsar una duración abre un diálogo con dos elecciones: **cuándo se puede salir** (ahora
mismo / 30 min / 2 h / hasta el final — 30 min preseleccionado) y **qué protege el Zen**
(llamadas salientes / entrantes / ambas — salientes preseleccionado). Durante el plazo
elegido, detener o acortar el Zen se rechaza **incluso con el código**; los controles de
salida del alcance elegido se desactivan y la app muestra « Salida posible a las HH:mm ».
Desinstalar sigue siendo posible y el diálogo lo dice. Ningún permiso, rol o servicio nuevo:
solo una preferencia local en el DataStore privado, escrita atómicamente con el vencimiento.
Un vencimiento, un propietario de *No molestar*, una alarma.

### 📇 Círculo de confianza (lista blanca)
Una pestaña **Contactos** permite designar hasta **3 personas** cuyas llamadas siempre
pasan, incluso en plena franja de protección.
- El contacto se elige en la agenda de Android (botón **+**): el selector del sistema solo
  presta la ficha elegida. Hasta la 1.8.0 la app nunca pidió `READ_CONTACTS`; desde la
  **1.9.0** el permiso se pide **solo** si activas el filtrado de llamadas entrantes
  (más abajo), y la agenda se consulta en memoria durante la llamada, sin copiarla ni
  guardarla.
- El contador `1 / 3` permanece visible; al llegar a 3, el botón de añadir desaparece.
- Al igual que desactivar una franja, **añadir o quitar** un contacto exige el código: es
  una acción que modifica la protección.
- La comparación se hace en **E.164**, así que `06 12 34 56 78`, `+33 6 12 34 56 78` y
  `0033612345678` se reconocen como el mismo número (mediante `libphonenumber`).
- Una llamada autorizada está **limitada a 3 minutos de conversación**: una burbuja
  flotante muestra «Tiempo restante» y el cronómetro (`2:59 / 3:00`), la notificación
  repite la mención y una vibración avisa a los 0:30 y a los 0:00.
  La cuenta atrás empieza en la **conexión** (el tono de llamada no consume tiempo de
  conversación) y, a las 0:00, la llamada **se cuelga automáticamente** si se concede el
  permiso `ANSWER_PHONE_CALLS`. Este permiso es **opcional**: se solicita durante la
  instalación, se puede rechazar y conceder más tarde desde la pestaña Seguridad. Sin él,
  el límite de 3 minutos sigue siendo un recordatorio visual (burbuja, notificación,
  vibración).

### 🌬️ Pantalla de pausa
Cuando se bloquea una llamada, aparece una pantalla completa (incluso con el teléfono
bloqueado):
- círculo de respiración animado y **vibración suave sincronizada**;
- un mensaje amable en lugar de un simple «Llamada bloqueada»;
- un botón **Cerrar** deliberadamente inactivo durante unos segundos.

### 🔔 Una sola alerta
Cuando se bloquea una llamada, aparece **una** notificación «Llamada bloqueada» y vibra una
vez. Nunca se repite: la llamada ya está rechazada, insistir cada 30 segundos no aporta
nada y empuja a desactivar las notificaciones de la app. Desaparece con un toque (pantalla
de pausa) o con un deslizamiento.

### 📜 Historial
Cada decisión se registra localmente: número, fecha, estado
(`Bloqueada`, `Autorizada (lista blanca)`, `Cerrada por el usuario`).
Las entradas de más de **90 días** se purgan automáticamente.

### 🔒 Bloqueo de protección
Un **código alfanumérico** (mínimo 6 caracteres, al menos una letra y un dígito) es
**obligatorio desde la primera apertura** de la app: imposible ignorarlo, imposible
eliminarlo después. Impide desactivar la protección en un arrebato. Solo se solicita para
las acciones que **debilizan** la protección — nunca para bloquear una llamada o añadir una
franja. Consulta [Bloqueo de protección](#bloqueo-de-protección).

### 🛡️ Robustez
- **Ningún servicio permanente**: el bloqueo no depende de que la app siga viva — Telecom la
  reinicia en frío en cada llamada. Solo se programa una alarma, al inicio y al final de una
  franja, para restablecer el sonido cuando *Silencio durante la pausa* está activo.
- **Alarmas exactas**: si Android deniega las alarmas exactas con *Silencio durante la pausa*
  activo, un aviso lo explica y abre el ajuste del sistema; mientras siga denegada, el sonido
  puede volver tarde.
- **Reinicio**: la protección se rearma tras un reinicio o una actualización.
- **Fail-open**: cualquier error, cualquier tiempo de espera agotado o la muerte del
  servicio deja pasar la llamada. El peor escenario es «la llamada pasa», nunca «la
  llamada se pierde».

---

## Bloqueo de protección

El enemigo no es un atacante: eres **tú**, en un mal día. Por eso el bloqueo está diseñado
para resistir la impulsividad, no para proteger un secreto.

### Obligatorio, no opcional

En el primer arranque, la app muestra una pantalla única: **elegir el código**. Mientras no
exista, no se puede acceder a ninguna franja, ni al rol Telecom, ni a ningún ajuste. La
versión 1.1.0 dejaba el código como opcional: se podía activar la protección y luego
desactivarla sin haber definido nada. Está corregido: el código se crea en frío, antes que
todo lo demás, y ya no se puede eliminar desde la app (solo un **cambio**, con el código
anterior, es posible).

El código se crea **bloqueado**: incluso en los segundos posteriores a su creación,
desactivar una franja vuelve a pedir el código. Sin periodo de gracia.

### Qué exige el código

| Acción | Código necesario |
|---|---|
| Desactivar una franja activa | ✅ |
| Eliminar una franja (incluido un Zen en curso) | ✅ |
| Cambiar el código | ✅ |
| Bloquear una llamada, añadir una franja, activar el Zen | ❌ |
| Consultar el historial | ❌ |

### Cómo se almacena

- **PBKDF2-HMAC-SHA256**, sal aleatoria de 16 bytes, **120 000 iteraciones**, 256 bits.
- El código **nunca** se escribe en claro: solo se conservan la sal, el hash y el número de
  iteraciones en DataStore.
- Comparación en tiempo constante (`MessageDigest.isEqual`).
- El estado «desbloqueado» existe **solo en memoria**: muere con el proceso y se restablece
  tras **60 segundos** en segundo plano.

### Retardo progresivo

Tres intentos libres, luego 30 s, 1 min, 2 min, 4 min… hasta **15 minutos** entre intentos.
El contador se persiste: matar la app no lo reinicia; reiniciar el teléfono tampoco.

### Anti-desinstalación: retirada en la 1.7.0

Las versiones anteriores usaban un **administrador de dispositivos** (sin política) para
frenar una desinstalación impulsiva. Se **retiró en la 1.7.0**: Google Play considera un uso
abusivo un administrador cuyo único efecto es bloquear la desinstalación, y el beneficio se
limitaba a dos toques más.

Desinstalar la app vuelve a ser una acción normal de Android. **La 1.7.0 no solicita,
declara ni deja ningún administrador de dispositivos.** La protección contra el impulso vive
en el código, no en el instalador.

> Si vienes de una 1.6.x y habías activado el antiguo administrador, Android aún puede
> mostrar Instant Pause en *Ajustes → Seguridad → Aplicaciones de administración*.
> Desactívalo una vez ahí: la 1.7.0 ya no lo declara y no puede hacerlo por ti.

### Lo que el bloqueo no hace

- **No** impide abrir la app (decisión asumida: la protección debe seguir siendo
  consultable).
- No resiste a `adb`, al modo seguro ni a un borrado de los datos de la app.
- No impide una desinstalación: nada en la app puede hacerlo.
- **Código olvidado = ninguna recuperación posible**: hay que borrar los datos de la app
  (lo que también elimina las franjas) o desinstalarla.

---

## Cómo funciona

Instant Pause utiliza la API **Android Telecom** `CallRedirectionService`, disponible desde
Android 10 mediante el rol del sistema `ROLE_CALL_REDIRECTION`.

```mermaid
sequenceDiagram
    participant U as Usuario
    participant T as Telecom
    participant S as CallRedirectionService
    participant D as Dominio
    participant P as PauseActivity

    U->>T: Llamada saliente
    T->>S: onPlaceCall(handle, account, …)
    Note over S: ¿Emergencia? → placeCallUnmodified()
    S->>D: ShouldBlockCallUseCase (async, timeout 2 s)
    D-->>S: Allow | Block
    alt Allow
        S->>T: placeCallUnmodified()
    else Block
        S->>T: cancelCall()
        S->>S: log + PauseForegroundService + notificación
        S->>P: Pantalla de pausa
    end
```

Puntos de diseño importantes:

1. **Ninguna E/S en el hilo de callback de Telecom** — la decisión se calcula en un
   `CoroutineScope(SupervisorJob + Dispatchers.IO)`, con un tiempo de espera de 2 s.
2. **Una sola respuesta por llamada** — una guarda `AtomicBoolean` por llamada impide la
   doble respuesta (que provocaría una `IllegalStateException` en el lado de Telecom).
3. **Fail-open explícito** — cada fallo se registra, nunca en silencio.
4. **Notificación síncrona en `decline()`** — Telecom destruye el servicio justo después de
   `cancelCall()`; un `launch()` se cancelaría antes de ejecutarse.

---

## Arquitectura

Organización en cuatro capas, sin dependencia del dominio hacia la UI o Android.

Desde la 1.8.0, **no se ejecuta ningún servicio permanente ni watchdog**. Un servicio
`specialUse` de corta duración abre la pantalla de pausa; `BootReceiver` y `AlarmManager` solo
restablecen el modo de sonido al arrancar y en los límites de las franjas.

```
app/src/main/java/com/instantpause/app/
├── CoolDownApplication.kt          # @HiltAndroidApp
├── data/
│   ├── datastore/ProtectionPrefs.kt    # DataStore: Zen, rol, banner, hash del código
│   ├── local/                          # Room: entidades, DAO, base, converters
│   └── repository/RepositoryImpls.kt   # Implementaciones + purga de 90 días
├── di/                                 # Módulos Hilt (DataStore, seguridad, hasher, reloj)
├── domain/
│   ├── model/Models.kt                 # Schedule, WhitelistEntry, BlockedLog
│   ├── phone/                          # PhoneNumberAnalyzer (interfaz) + implementación
│   ├── repository/Repositories.kt      # Contratos
│   ├── security/                       # PassphrasePolicy, PBKDF2, retardos, AppLockManager
│   └── usecase/ShouldBlockCallUseCase.kt  # Núcleo: Allow / Block
├── system/
│   ├── CoolDownCallRedirectionService.kt  # Intercepción Telecom
│   ├── PauseForegroundService.kt          # Apertura de la UI desde segundo plano
│   ├── ProtectionAlarmScheduler.kt        # Una alarma en los límites de las franjas (sonido)
│   ├── ProtectionAlarmReceiver.kt         # Despertar al inicio/fin de una franja
│   ├── ProtectionAlertNotifier.kt         # Canales + notificaciones
│   └── BootReceiver.kt                    # Tras reinicio / actualización
└── ui/
    ├── main/      # Inicio, banner de ayuda, activación del rol
    ├── schedule/  # Franjas + historial (Compose)
    ├── security/  # Bloqueo: código, retardos
    ├── pause/     # Pantalla de pausa sensorial
    ├── logs/      # Registro detallado
    └── theme/     # Material 3
```

**Decisión de negocio** (`ShouldBlockCallUseCase`):

```
¿Emergencia?               → Allow(EMERGENCY_NUMBER)   // nunca bloqueada
¿Sin protección activa?    → Allow(PROTECTION_INACTIVE)
¿Lista blanca?             → Allow(WHITELISTED)        // prioritaria sobre Zen y franjas
Si no                      → Block(EMERGENCY_MODE | SCHEDULE_WINDOW)
Error / timeout            → Allow(FAIL_OPEN)
```

---

## Stack técnico

| Categoría | Elección |
|---|---|
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 (BOM 2026.02.01) |
| Inyección de dependencias | Hilt 2.60.1 (KSP) |
| Base local | Room 2.8.5 |
| Preferencias | DataStore Preferences 1.2.1 |
| Números | libphonenumber 9.0.41 |
| Build | AGP 9.4.1 · JDK 17 |
| SDK | `minSdk 29` (Android 10) · `targetSdk 37` |

Sin dependencia de red, sin analítica, sin cuenta.

---

## Instalación

### Descarga

El último APK firmado está en **[Releases](../../releases/latest)**:

**[⬇ InstantPause-1.9.2](../../releases/download/v1.9.2/InstantPause-1.9.2.apk)** - 6,8 MB · Android 10+

La versión anterior es **[⬇ InstantPause-1.9.1](../../releases/download/v1.9.1/InstantPause-1.9.1.apk)** - Android 10+.
Ambas usan el mismo paquete `com.instantpause.app` y la misma clave de firma: la 1.9.2 se
instala sobre la 1.8.0, la 1.9.0 o la 1.9.1 conservando tus datos. Las builds de debug usan
`com.instantpause.app.debug` y pueden convivir.

> La 1.8.0 ya está **disponible en Google Play**. Su APK firmado también se adjunta a la
> release `v1.8.0` y sigue siendo la descarga directa.

Google Play: **https://play.google.com/store/apps/details?id=com.instantpause.app** (1.8.0).

```bash
# Verificar la integridad del archivo descargado
sha256sum InstantPause-1.9.2.apk
sha256sum InstantPause-1.9.1.apk
# 001642cdb50e8c8832098b443976a025a7a917a6dfb80ea17c016e914e694c5b
# 6418a6329d88eff668208588aa92ae5698681c10ebfb5f2ce8ce77d8c7aa695a
```

> 🔄 **Paquete renombrado en 1.4.0**: las versiones 1.3.x y anteriores usaban
> `com.cooldown.app`. Android no sabe pasar de un paquete a otro: para instalar la 1.4.0,
> **desinstala primero la versión anterior** (desactivando su administrador de dispositivos
> desde la pestaña Seguridad). El código, las franjas y los contactos autorizados deben
> crearse de nuevo.

> ⚠️ Si ya hay una versión de **debug** instalada, desinstálala primero: la firma es
> distinta y Android rechazará la actualización (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). El
> paquete de debug es `com.instantpause.app.debug`.

> 🛡️ Algunos antivirus preinstalados (AVG/Avast en itel, Infinix…) muestran «aplicación
> sospechosa» para cualquier APK instalado fuera de Play Store. Es una heurística sobre la
> **fuente**, no un análisis del código: no pulses «ELIMINAR».

### Requisitos
- Android **10 (API 29)** o superior.
- El fabricante debe exponer el rol **Call Redirection**
  (disponible en casi todos los dispositivos, no garantizado en algunos forks muy
  modificados).

### Pasos
1. Instala el APK (release o build local).
2. Abre la app → **elige tu código de protección**. Es obligatorio: la pantalla no se puede
   saltar, y el código ya no podrá eliminarse después.
3. Concede **Llamar y gestionar llamadas** (opcional): es lo que permite colgar la llamada
   a los 3 minutos. Puedes rechazarlo y concederlo más tarde desde la pestaña Seguridad —
   sin él, un contacto autorizado podría tenerte una hora al teléfono.
4. Acepta el rol **Redirección de llamadas**.
5. Permite la **visualización a pantalla completa** (Android 14+): el ajuste de Android se
   abre automáticamente. Este paso se propone **una sola vez** y no es bloqueante — sin él,
   la pantalla de pausa aparece como una simple notificación que hay que tocar.
6. Concede los permisos restantes:
   - **Notificaciones** (Android 13+) — para la alerta de bloqueo;
   - **Mostrar sobre otras apps** — para la pantalla de pausa.
7. Crea una franja horaria (o activa el modo Zen) y prueba con un número neutro.

---

## Google Play

Instant Pause está **disponible en Google Play** desde el **11 de diciembre de 2026**, con
la versión 1.8.0 (versionCode 19) en **178 países**:
**https://play.google.com/store/apps/details?id=com.instantpause.app**. La aplicación se
publica con el identificador **`com.instantpause.app`** — inmutable una vez creada la app
en Play Console.

| Elemento | Valor |
|---|---|
| Identificador | `com.instantpause.app` (debug: `com.instantpause.app.debug`) |
| Formato a subir | **`.aab`** (`gradlew :app:bundleRelease`) |
| Target | `targetSdk 37`, `minSdk 29` |
| Firma | keystore de release; Play App Signing gestiona después la clave de distribución |
| Recogida de datos | **ninguna** (ver [Privacidad](#privacidad)) |
| Política de privacidad | **https://ajanedouby.github.io/instant-pause-privacy/** |

Play Console exigía lo siguiente para la primera publicación (todo completado):

1. una **URL de política de privacidad** pública — hecho:
   **https://ajanedouby.github.io/instant-pause-privacy/** (GitHub Pages del repositorio
   público [`instant-pause-privacy`](https://github.com/AJANEDOUBY/instant-pause-privacy),
   generada desde [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) y servida también en
   [Markdown](https://ajanedouby.github.io/instant-pause-privacy/PRIVACY_POLICY.md));
2. el formulario **Seguridad de los datos** — aquí todo es local: «ningún dato recogido»;
3. la **justificación de los permisos sensibles**, que se redacta al enviar:
   - `ANSWER_PHONE_CALLS` (opcional): colgar a los 3 minutos una llamada a un contacto autorizado;
   - servicio en primer plano `specialUse`: mostrar la pantalla de pausa y el temporizador de
     llamada;
   - `USE_FULL_SCREEN_INTENT`: mostrar la pantalla de pausa sobre el bloqueo;
4. la declaración de uso de los **servicios en primer plano** (formulario aparte).

> ⚠️ La revisión de Play es el punto de fricción, no el código: `ANSWER_PHONE_CALLS` es uno
> de los permisos más examinados. El repositorio de GitHub sigue siendo el canal de
> distribución de los APK firmados, independientemente de la Store.

---

## Compilación

```bash
# Clonar
git clone https://github.com/AJANEDOUBY/InstantPause-App.git
cd InstantPause-App

# APK de debug
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Pruebas unitarias
./gradlew :app:testDebugUnitTest
```

En Windows: `gradlew.bat`.

El archivo `local.properties` (ruta del SDK) no está versionado — Android Studio lo genera
automáticamente, o indica `sdk.dir=/ruta/a/Android/Sdk`.

### Publicar una release

El script `release.ps1` encadena todo: pruebas, build release (R8), firma, verificación,
etiqueta git y publicación en GitHub con el APK como asset.

```powershell
# Simulación completa, sin etiqueta ni publicación
.\release.ps1 -DryRun

# Con notas de release personalizadas
.\release.ps1 -Notes .\notes-1.8.0.md
```

Si las credenciales de firma están configuradas (ver abajo), Gradle produce directamente un
APK firmado: el script lo verifica en lugar de volver a firmarlo. Si no, produce un APK sin
firmar, que el script alinea y firma él mismo con el keystore.

Para una subida a Google Play, genera además el bundle:

```bash
./gradlew :app:bundleRelease
# → app/build/outputs/bundle/release/app-release.aab
```

### Firma: ningún secreto en el repositorio

`app/build.gradle.kts` no contiene **ninguna** contraseña: está versionado. Las
credenciales de firma se leen de `local.properties` (ignorado por git) o, en su defecto, de
variables de entorno — práctico para una CI.

```properties
# local.properties — no hacer commit nunca (ya está en .gitignore)
signing.storeFile=keystore/cooldown-release.jks
signing.storePassword=…
signing.keyAlias=cooldown
signing.keyPassword=…
```

Variables equivalentes: `SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
`SIGNING_KEY_PASSWORD`.

Sin estos valores (o sin keystore), el build **no se rompe**: `assembleRelease` produce un
APK sin firmar, y `release.ps1` lo firma con `keystore/cooldown-release.jks`.

> ✅ La contraseña figuró en claro en `app/build.gradle.kts` hasta el commit `2fe34c4`.
> Se **cambió** el 7 de noviembre de 2026 y el historial público se **reescribió** con
> `git filter-repo` el 8 de noviembre de 2026. El valor antiguo está muerto: ya no abre el
> keystore, y Play App Signing no se vio afectado. Ver `docs/KEYSTORE.md`.

Requisitos:

- un **keystore** en `keystore/cooldown-release.jks` (ver `.gitignore`: este archivo no debe
  commitearse **nunca**);
- un **token de GitHub** en `$env:GITHUB_TOKEN`, o credenciales registradas en el gestor de
  credenciales de git (`git credential approve`).

La etiqueta creada es `v<versionName>`; hay que incrementar `versionName`/`versionCode` en
`app/build.gradle.kts` antes de cada publicación.

---

## Pruebas

174 pruebas unitarias cubren la lógica de negocio, sin dependencia de Android en tiempo de
ejecución:

| Suite | Cobertura |
|---|---|
| `ScheduleTest` (11) | franjas, límites incluidos/excluidos, días, cruce de medianoche |
| `ScheduleViewModelTest` (7) | el modo Zen no crea franjas, duración acotada, acortar exige el código |
| `ShouldBlockCallUseCaseTest` (8) | emergencia, modo Zen, franja, lista blanca, caducidad, región por defecto |
| `EmergencyNumberMatcherTest` (6) | 112/15/17/18/19, separadores, números normales, región de respaldo |
| `DndControllerTest` (12) | filtro anterior memorizado, corte manual no reaplicado, restauración al final |
| `PauseMessagePolicyTest` (4) | entrada vacía, espacios reducidos, longitud acotada, frase conservada |
| `ProtectionPrefsTest` (3) | mensaje guardado, normalización, borrado → frase por defecto |
| `BlockStatusConvertersTest` (2) | mapeo Room ↔ `BlockStatus`, valor desconocido |
| `PassphrasePolicyTest` (7) | longitud, letra + dígito, normalización, acentos |
| `PassphraseHasherTest` (7) | determinismo, sal, código correcto/incorrecto, hash corrupto |
| `LockoutPolicyTest` (4) | intentos libres, duplicación, tope de 15 min, contador |
| `AppLockManagerTest` (20) | ciclo de vida, código creado bloqueado, reinicio, retardo persistido, rebloqueo 60 s, cambio/eliminación, fallo de almacenamiento |
| `CallTimerTextTest` (3) | formato `2:59 / 3:00`, segundos con dos dígitos, dígitos latinos sea cual sea la locale |
| `LanguageTagsTest` (5) | `fr-FR`/`es-419`/`FR`, idioma no traducido → idioma del teléfono |
| `OnboardingStageTest` (11) | orden de los pasos: código → colgar → rol → pantalla completa → app |
| `ExactAlarmNoticeTest` (4) | aviso de alarmas exactas: API 31+, silencio activo, permiso ausente, oculto en otro caso |
| `ExampleUnitTest` (1) | comprobación de que el lanzador de pruebas funciona |

Es decir, **174 pruebas** en total (la tabla anterior recoge las suites históricas; las
incorporaciones de 1.8.0/1.9.0 cubren los límites de No molestar, la política de filtrado,
el plazo y el alcance del Zen, y los números de emergencia; la 1.9.1 añade el aviso de alarmas
exactas y la 1.9.2 corrige la indicación de batería).

```bash
./gradlew :app:testDebugUnitTest
# → app/build/reports/tests/testDebugUnitTest/index.html
```

El use case depende de la interfaz `PhoneNumberAnalyzer` (y no de la implementación
Android), lo que permite ejecutarlo con fakes en memoria.

> Los escenarios que implican Telecom (intercepción real, servicios en primer plano,
> notificaciones) deben validarse en un **dispositivo físico**: el emulador no siempre
> expone el rol `ROLE_CALL_REDIRECTION`.

---

## Permisos

| Permiso | Motivo |
|---|---|
| `BIND_CALL_REDIRECTION_SERVICE` | Acceso al flujo Telecom (concedido mediante el rol del sistema, no por el usuario) |
| `BIND_SCREENING_SERVICE` *(1.9.0)* | Rol de filtrado: dejar pasar o rechazar una llamada entrante con el Zen activo |
| `READ_CONTACTS` *(1.9.0, opcional)* | Permitir que Android entregue al filtrado las llamadas de contactos guardados — búsqueda en memoria solo durante la llamada |
| `POST_NOTIFICATIONS` | Alerta única de bloqueo |
| `VIBRATE` | Respuesta háptica de la pantalla de pausa |
| `SYSTEM_ALERT_WINDOW` | Mostrar la pantalla de pausa sobre el marcador |
| `USE_FULL_SCREEN_INTENT` | Visualización en pantalla bloqueada — se propone una vez al instalar en Android 14+ (no bloqueante) |
| `RECEIVE_BOOT_COMPLETED` | Rearme tras el reinicio |
| `SCHEDULE_EXACT_ALARM` | Despertar al inicio/fin de una franja para restablecer el sonido (solo si *Silencio durante la pausa* está activo; el aviso abre el ajuste de alarmas exactas, recurso inexacto si sigue denegado) |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Pantalla de pausa y temporizador de llamada (de corta duración, sin servicio permanente) |
| `ANSWER_PHONE_CALLS` | Colgar a las 3:00 la llamada a un contacto autorizado — opcional, se puede conceder más tarde en la pestaña Seguridad |
| `ACCESS_NOTIFICATION_POLICY` | Opcional: activa « No molestar » durante una franja (se concede en la pestaña Seguridad, desactivado por defecto) |

---

## Límites conocidos

- **Llamadas VoIP no cubiertas** (WhatsApp, Signal, Messenger, Telegram) — *próximo
  proyecto, fuera del alcance de la 1.8.x*. Estas apps no llaman a través de Telecom: abren
  su propio flujo de audio, y `CallScreeningService` nunca se consulta. Ninguna API de
  Android permite a una app de terceros ver ni rechazar una llamada VoIP. En concreto,
  durante una franja protegida:
  - una llamada de WhatsApp o Signal sale **normalmente**;
  - Instant Pause no la ve, no la muestra en el historial y no muestra la pantalla de
    pausa;
  - solo se cubren las **llamadas telefónicas clásicas**.

  La única pista realista es un **servicio de accesibilidad** que detecte la apertura de la
  ventana de llamada y superponga la pantalla de pausa. Tres razones para no haberlo hecho:
  1. el bloqueo sería **parcial y tardío**: se puede interponer una pantalla antes de la
     conexión, pero no cancelar una llamada ya establecida;
  2. el permiso «Accesibilidad» da lectura de **todo** lo que se muestra, mensajes
     incluidos; para una app que vende tranquilidad, este compromiso debe elegirlo
     explícitamente el usuario, no heredarse de una actualización;
  3. la detección depende del texto y de la estructura de la UI de cada app: se rompe con
     cada rediseño de WhatsApp o Signal.

  Mientras tanto, el alcance es asumido y se muestra como tal: **las llamadas de
  aplicaciones no se bloquean**. Ver la [hoja de ruta](#hoja-de-ruta).
- **Números de emergencia**: deliberadamente fuera de alcance, y **no testeables** en
  desarrollo.
- **Colgado a las 3:00 condicionado a `ANSWER_PHONE_CALLS` (opcional)**:
  `TelecomManager.endCall()`, la única API que permite a una app de terceros cortar una
  línea, exige este permiso. Rechazado o retirado, la llamada no se corta: el límite de
  3 minutos sigue siendo un recordatorio visual (burbuja, notificación, vibración). Una vez
  concedido, la llamada se corta en seco al final del temporizador. La burbuja desaparece
  sola al colgar; si la llamada nunca se estableció (ocupado, sin respuesta), puede
  permanecer hasta el vencimiento de los 3 minutos.
- **Rol revocable**: si el sistema retira `ROLE_CALL_REDIRECTION` (otra app de filtrado, una
  actualización), la protección se detiene; la app lo detecta y muestra un banner.
- **Bloqueo evitable**: el código protege los ajustes de la app, no el sistema. `adb`, un
  borrado de datos, el modo seguro o una desinstalación desde los Ajustes siguen siendo
  posibles. Ver [Bloqueo de protección](#bloqueo-de-protección).
- **Respuesta interactiva**: la autorización con un toque (`allowInteractiveResponse` de
  Telecom) aún no está implementada — el bloqueo es binario.
- **Fork de fabricante**: las capas muy agresivas (gestión de batería, autostart) pueden
  **retrasar `BOOT_COMPLETED`** hasta no entregarlo nunca. En estos
  dispositivos (itel/Transsion, Xiaomi, Infinix…), permite Instant Pause en **Inicio
  automático** y **sin restricciones de energía**. La app muestra un banner ámbar mientras
  falte la exención de energía. La intercepción de llamadas, en cambio, **sigue
  funcionando**: Telecom reinicia el proceso en frío en cada llamada.

---

## Hoja de ruta

- [ ] Respuesta interactiva mediante `redirectCall()` (autorizar la llamada desde la
      pantalla de pausa)
- [ ] Bloqueo de llamadas VoIP: overlay mediante servicio de accesibilidad al abrir
      WhatsApp/Signal/Telegram durante una franja protegida (código o respiración para
      entrar). **Aplazado** — ver [Límites conocidos](#límites-conocidos) para los
      compromisos que hay que decidir antes de escribir código.
- [ ] Franjas por defecto propuestas en el primer arranque
- [ ] Importación de contactos para la lista blanca
- [ ] Estadísticas (llamadas evitadas por semana)
- [ ] Widget / mosaico de ajustes rápidos para el modo Zen
- [ ] Pruebas instrumentadas (PauseActivity, servicios en primer plano)

---

## Privacidad

La política completa está en [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) y publicada en línea en
**https://ajanedouby.github.io/instant-pause-privacy/**.

- **Ninguna conexión de red.** La app no contiene ni cliente HTTP ni SDK publicitario.
- **Ninguna cuenta, ningún identificador.**
- Franjas, lista blanca e historial permanecen en el almacenamiento privado de la
  aplicación (Room + DataStore).
- `android:allowBackup="false"`: sin copia de seguridad automática en la nube.
- El historial de llamadas de Instant Pause es **distinto** del registro de llamadas del
  sistema.

---

## Aviso

Instant Pause es una herramienta de autodisciplina, no un dispositivo médico ni un control
parental. No sustituye a un acompañamiento profesional si tus dificultades están
relacionadas con tu salud.

Prueba siempre la aplicación con un **número neutro** antes de contar con ella a diario.
