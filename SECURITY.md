# Security Policy / Política de seguridad / Politique de sécurité / 安全政策 / सुरक्षा नीति

**Languages / Idiomas / Langues / 语言 / भाषाएँ:** [English](#english) · [Español](#español) · [Français](#français) · [简体中文](#简体中文) · [हिन्दी](#हिन्दी)

---

<a id="english"></a>
## English — Security Policy

### Supported Versions

Only versions published since the package rename are maintained.

| Version | Supported          | Notes |
| ------- | ------------------ | ----- |
| 1.8.x   | :white_check_mark: | Package `com.instantpause.app` — latest release (Android 17 / SDK 37, watchdog-free architecture) |
| 1.7.x   | :x:                | Package `com.instantpause.app` — upgrade to 1.8.x |
| 1.6.x   | :x:                | Package `com.instantpause.app` — upgrade to 1.8.x |
| 1.5.x   | :x:                | Package `com.instantpause.app` — upgrade to 1.8.x |
| 1.4.x   | :x:                | Package `com.instantpause.app` — upgrade to 1.8.x |
| 1.3.x   | :x:                | Package `com.cooldown.app`, replaced — no upgrade path to 1.4.x or later |
| < 1.3   | :x:                | Obsolete |

A fixed vulnerability is only backported to the latest minor release. Older versions receive no patches: please install the latest release.

### Reporting a Vulnerability

**Do not create a public issue.** Use GitHub's private vulnerability reporting form:

> **https://github.com/AJANEDOUBY/instant-pause-privacy/security/advisories/new**
>
> *Security* tab → *Report a vulnerability*

The source code is public (https://github.com/AJANEDOUBY/InstantPause-App), while the private reporting form is hosted on the `instant-pause-privacy` repository, which also serves as the contact point for the privacy policy. Your report remains **private** and visible only to the author until publication.

If you prefer email: **janedouby@gmail.com**. Reports sent by email are handled with the same confidentiality, though GitHub is preferred for tracking and credit.

#### Response Timelines

| Stage | Target Timeline |
| ----- | --------------- |
| Acknowledgment | 72 hours |
| Assessment and severity (CVSS) | 7 days |
| Patch, or decision not to fix | 30 days for a critical flaw, 90 days otherwise |

You will be notified at every stage, including if the report is declined, along with the reason.

#### What to Include

- Application version, Android version, and device model;
- Precise and minimal steps to reproduce;
- Expected vs. actual behavior;
- A screen recording or screenshot if possible — **never** include real personal data (phone numbers, names, or screenshots of your contacts list).

#### Coordinated Disclosure

We ask for a **90-day** window before any public disclosure, or less if a patch is released earlier. The reporter is credited in the release notes unless anonymity is requested.

No financial bounty is offered: this is a volunteer, non-commercial project.

### Scope

The adversary targeted by this application is not a remote attacker—it is **you, on a bad day**. The security model is a guardrail, not a vault. Therefore, the vulnerabilities we care about are bypasses **without knowing the PIN/code**.

#### In Scope

| Topic | Example of a Valid Vulnerability |
| ----- | -------------------------------- |
| Code bypass | Ending an active schedule, removing a whitelisted contact, or changing protection settings without entering the code |
| Hashing flaw | Reversible hash, predictable salt, non-constant-time comparison, or code stored in plaintext anywhere |
| Lockout / Rate limiting | Bypassing the failed-attempt lockout (device reboot, system clock change, partial reinstall) |
| Time schedule | Blocking a call outside an active window, or failing to block a call during an active window (excluding fail-open, see below) |
| Emergency numbers | Blocking an emergency number, or routing a test call to a real emergency service |
| Whitelisted contacts | Exceeding the 3-contact limit, or accessing contacts without permission |
| Do Not Disturb (optional) | Leaving DND active after a schedule ends, overwriting the user's original DND state, or altering DND when the option is disabled |
| Data leakage | Writing app data outside private storage, undeclared cloud backup, or any network request |
| Privilege escalation | An exported component (`BootReceiver`, service, activity, or provider) allowing another app to disable protection |
| Exposed secret | API key, password, or token committed to this repository |

#### Out of Scope

- **A rooted device or authorized USB debugging:** Android's sandbox no longer protects anything; this is not an application vulnerability.
- **Someone who knows your code:** That is how it is designed to work.
- **Physical access to an unlocked device:** Exiting the app, clearing app data in Android settings, or revoking a permission is a user choice, not a bypass.
- **Fail-open behavior:** On error or timeout, the call is allowed through. This is **intentional**—it is better to let a call through than to block an emergency. Any report requesting fail-closed behavior will be declined.
- **Blocking WhatsApp / VoIP calls:** Not currently covered; this is not a regression.
- Dependency vulnerabilities with no demonstrable impact on the application.
- Missing signature, certificate, or anti-reversing hardening on a debug APK.

---

<a id="español"></a>
## Español — Política de seguridad

### Versiones compatibles

Solo se mantienen las versiones publicadas desde el cambio de nombre del paquete.

| Versión | Compatible         | Notas |
| ------- | ------------------ | ----- |
| 1.8.x   | :white_check_mark: | Paquete `com.instantpause.app` — última versión (Android 17 / SDK 37, arquitectura sin watchdog) |
| 1.7.x   | :x:                | Paquete `com.instantpause.app` — actualizar a 1.8.x |
| 1.6.x   | :x:                | Paquete `com.instantpause.app` — actualizar a 1.8.x |
| 1.5.x   | :x:                | Paquete `com.instantpause.app` — actualizar a 1.8.x |
| 1.4.x   | :x:                | Paquete `com.instantpause.app` — actualizar a 1.8.x |
| 1.3.x   | :x:                | Paquete `com.cooldown.app`, reemplazado — sin actualización posible a 1.4.x o superior |
| < 1.3   | :x:                | Obsoleta |

Una vulnerabilidad corregida solo se aplica a la última versión menor. Las versiones anteriores no reciben parches: instale la última versión publicada.

### Informar de una vulnerabilidad

**No cree un *issue* público.** Utilice el formulario privado de GitHub:

> **https://github.com/AJANEDOUBY/instant-pause-privacy/security/advisories/new**
>
> Pestaña *Security* → *Report a vulnerability*

El código fuente es público (https://github.com/AJANEDOUBY/InstantPause-App), pero el formulario de reporte privado está habilitado en el repositorio `instant-pause-privacy`, que también sirve como punto de contacto para la política de privacidad. El informe permanece **privado** y visible únicamente para el autor hasta su publicación.

Si prefiere el correo electrónico: **janedouby@gmail.com**. Los informes se tratan con la misma confidencialidad, aunque se prefiere GitHub para el seguimiento y el reconocimiento.

#### Plazos

| Etapa | Plazo previsto |
| ----- | -------------- |
| Acuse de recibo | 72 h |
| Evaluación y gravedad (CVSS) | 7 días |
| Corrección o decisión de no corregir | 30 días para un fallo crítico, 90 días en los demás casos |

Se le informará en cada etapa, incluso si el informe es rechazado, indicando el motivo.

#### Qué incluir

- Versión de la aplicación y de Android, modelo del dispositivo;
- Pasos de reproducción precisos y mínimos;
- Comportamiento esperado frente al obtenido;
- Una grabación de pantalla o captura si es posible — **nunca** incluya datos personales reales (números de teléfono, nombres ni capturas de su agenda).

#### Divulgación coordinada

Solicitamos un plazo de **90 días** antes de cualquier publicación pública, o menos si se publica un parche antes. El investigador recibirá crédito en las notas de la versión, salvo que solicite el anonimato.

No se ofrece recompensa económica: es un proyecto voluntario y sin ingresos.

### Alcance

El adversario al que apunta esta aplicación no es un atacante remoto, sino **usted mismo, en un mal día**. El modelo de seguridad es el de una barandilla de protección, no el de una caja fuerte. Por lo tanto, las vulnerabilidades relevantes son las evasiones **sin conocer el código**.

#### Dentro del alcance

| Tema | Ejemplo de vulnerabilidad válida |
| ---- | -------------------------------- |
| Evasión del código | Detener una franja horaria, eliminar un contacto permitido o modificar los ajustes de protección sin introducir el código |
| Fallo de hash | Huella reversible, sal predecible, comparación no constante o código almacenado en texto plano en algún lugar |
| Temporización / Bloqueo | Evadir el bloqueo tras varios intentos fallidos (reinicio, cambio de hora, reinstalación parcial) |
| Franja horaria | Llamada bloqueada fuera de horario o llamada no bloqueada durante una franja activa (salvo *fail-open*, ver abajo) |
| Números de emergencia | Bloqueo de un número de emergencia o enrutamiento de una llamada de prueba hacia un servicio real de emergencia |
| Contactos permitidos | Superar el límite de 3 contactos o acceder a la agenda sin permiso |
| No molestar (opcional) | Dejar el filtro activo al finalizar la franja, sobrescribir el ajuste original del usuario o modificarlo con la opción desactivada |
| Fuga de datos | Escritura de datos fuera del almacenamiento privado, copia en la nube no declarada o petición de red |
| Elevación de privilegios | Un componente exportado (`BootReceiver`, servicio, actividad o proveedor) que permita a otra app desactivar la protección |
| Secreto expuesto | Clave, contraseña o token versionado en este repositorio |

#### Fuera del alcance

- **Un dispositivo rooteado o con depuración USB autorizada:** el entorno aislado (*sandbox*) de Android deja de proteger; no es un fallo de la aplicación.
- **Alguien que conozca su código:** está diseñado para funcionar así.
- **Acceso físico al dispositivo desbloqueado:** salir de la app, borrar los datos desde los ajustes de Android o revocar un permiso es una decisión del usuario, no una evasión.
- **Comportamiento *fail-open*:** en caso de error o tiempo de espera agotado, la llamada pasa. Es **intencionado** — es preferible dejar pasar una llamada que bloquear una emergencia. Se rechazará cualquier informe que pida *fail-closed*.
- **Bloqueo de llamadas WhatsApp / VoIP:** no cubierto actualmente; no constituye una regresión.
- Vulnerabilidades en dependencias sin impacto demostrable en la aplicación.
- Ausencia de firma, certificado o protección anti-ingeniería inversa en un APK de depuración (*debug*).

---

<a id="français"></a>
## Français — Politique de sécurité

### Versions supportées

Seules les versions publiées depuis le renommage du paquet sont maintenues.

| Version | Supportée          | Notes |
| ------- | ------------------ | ----- |
| 1.8.x   | :white_check_mark: | Paquet `com.instantpause.app` — dernière version (Android 17 / SDK 37, architecture sans watchdog) |
| 1.7.x   | :x:                | Paquet `com.instantpause.app` — passer en 1.8.x |
| 1.6.x   | :x:                | Paquet `com.instantpause.app` — passer en 1.8.x |
| 1.5.x   | :x:                | Paquet `com.instantpause.app` — passer en 1.8.x |
| 1.4.x   | :x:                | Paquet `com.instantpause.app` — passer en 1.8.x |
| 1.3.x   | :x:                | Paquet `com.cooldown.app`, remplacé — aucune mise à jour possible vers 1.4.x ou plus |
| < 1.3   | :x:                | Obsolète |

Une faille corrigée n'est rétroportée que sur la dernière version mineure. Les versions antérieures ne reçoivent aucun correctif : il faut installer la dernière release.

### Signaler une vulnérabilité

**Ne créez pas d'issue publique.** Utilisez le formulaire privé de GitHub :

> **https://github.com/AJANEDOUBY/instant-pause-privacy/security/advisories/new**
>
> Onglet *Security* → *Report a vulnerability*

Le code source est public (https://github.com/AJANEDOUBY/InstantPause-App), mais le formulaire de signalement privé est ouvert sur le dépôt `instant-pause-privacy`, qui sert aussi de point de contact pour la politique de confidentialité. Le rapport y reste **privé** et visible de l'auteur uniquement jusqu'à publication.

Si vous préférez l'e-mail : **janedouby@gmail.com**. Les rapports y sont traités avec la même confidentialité, mais GitHub reste préférable pour le suivi et le crédit.

#### Délais

| Étape | Délai visé |
| ----- | ---------- |
| Accusé de réception | 72 h |
| Évaluation et gravité (CVSS) | 7 jours |
| Correctif, ou décision de ne pas corriger | 30 jours pour une faille critique, 90 jours sinon |

Vous serez informé à chaque étape, y compris si le rapport est refusé, avec la raison.

#### Ce qu'il faut inclure

- version de l'application et d'Android, modèle d'appareil ;
- étapes de reproduction, précises et minimales ;
- comportement attendu / obtenu ;
- un enregistrement ou une capture si possible — **jamais** de données personnelles réelles (numéros, noms, captures d'écran de votre répertoire).

#### Divulgation coordonnée

Nous demandons un délai de **90 jours** avant toute publication, ou moins si un correctif est publié plus tôt. Le rapport est crédité dans les notes de version, sauf demande d'anonymat.

Aucune récompense financière n'est offerte : le projet est bénévole et sans revenus.

### Périmètre

L'ennemi visé par cette application n'est pas un attaquant distant, c'est **vous, dans un mauvais jour**. Le modèle de sécurité est celui d'un garde-fou, pas d'un coffre-fort. Les vulnérabilités qui nous intéressent sont donc les contournements **sans le code**.

#### Dans le périmètre

| Sujet | Exemple de faille valable |
| ----- | ------------------------- |
| Contournement du code | Couper une plage, supprimer un contact autorisé ou modifier les réglages de protection sans saisir le code |
| Faille du hachage | Empreinte réversible, sel prévisible, comparaison non constante, code stocké en clair quelque part |
| Temporisation | Contournement du verrouillage après plusieurs essais (redémarrage, changement d'heure, réinstallation partielle) |
| Plage horaire | Appel bloqué hors plage, ou appel non bloqué pendant une plage active (hors fail-open, voir plus bas) |
| Numéros d'urgence | Un numéro d'urgence bloqué, ou un appel de test routé vers un vrai service d'urgence |
| Contacts autorisés | Dépassement de la limite de 3, ou accès au répertoire sans permission |
| Ne pas déranger (option) | Filtre laissé actif après la fin d'une plage, réglage d'origine de l'utilisateur écrasé, ou réglage modifié alors que l'option est désactivée |
| Fuite de données | Écriture de données de l'app hors de son stockage privé, sauvegarde cloud non déclarée, requête réseau |
| Élévation de privilèges | Un composant exporté (`BootReceiver`, service, activité ou fournisseur) permettant à une autre app de désactiver la protection |
| Secret exposé | Clé, mot de passe ou jeton versionné dans ce dépôt |

#### Hors périmètre

- **Un appareil rooté, ou un débogage USB autorisé** : le bac à sable Android ne protège plus rien, ce n'est pas une faille de l'application.
- **Quelqu'un qui connaît votre code** : il est fait pour ça.
- **Un accès physique à l'appareil déverrouillé** : sortir de l'app, vider les données depuis les réglages Android ou révoquer une permission est un choix de l'utilisateur, pas un contournement.
- **Le fail-open** : en cas d'erreur ou de délai dépassé, l'appel passe. C'est **volontaire** — mieux vaut laisser passer un appel que bloquer une urgence. Un rapport qui demande un fail-closed sera refusé.
- **Le blocage des appels WhatsApp / VoIP** : non couvert à ce jour, ce n'est pas une régression.
- Vulnérabilités des dépendances sans impact démontrable sur l'application.
- Absence de signature, de certificat ou de durcissement anti-reverse sur un APK de debug.

---

<a id="简体中文"></a>
## 简体中文 — 安全政策

### 受支持的版本

仅维护自包名更改后发布的版本。

| 版本  | 支持状态           | 备注 |
| ----- | ------------------ | ---- |
| 1.8.x | :white_check_mark: | 包名 `com.instantpause.app` — 最新版本（Android 17 / SDK 37，无看门狗后台架构） |
| 1.7.x | :x:                | 包名 `com.instantpause.app` — 请升级至 1.8.x |
| 1.6.x | :x:                | 包名 `com.instantpause.app` — 请升级至 1.8.x |
| 1.5.x | :x:                | 包名 `com.instantpause.app` — 请升级至 1.8.x |
| 1.4.x | :x:                | 包名 `com.instantpause.app` — 请升级至 1.8.x |
| 1.3.x | :x:                | 包名 `com.cooldown.app`，已弃用 — 无法直接升级至 1.4.x 或更高版本 |
| < 1.3 | :x:                | 已过时 |

修复的漏洞仅向后移植到最新的次要版本。旧版本不会收到任何补丁：请安装最新发布的版本。

### 报告漏洞

**请勿创建公开 Issue。** 请使用 GitHub 的私密漏洞报告表单：

> **https://github.com/AJANEDOUBY/instant-pause-privacy/security/advisories/new**
>
> *Security* 选项卡 → *Report a vulnerability*

源代码是公开的（https://github.com/AJANEDOUBY/InstantPause-App），但私密报告表单托管在 `instant-pause-privacy` 仓库中，该仓库同时作为隐私政策的联系渠道。在公开发布前，报告将保持**私密**状态，仅作者可见。

如果您更倾向于使用电子邮件：**janedouby@gmail.com**。邮件报告将获得同等的保密处理，但为了便于跟踪和致谢，建议优先使用 GitHub。

#### 响应时间表

| 阶段 | 目标时间 |
| ---- | -------- |
| 确认收到 | 72 小时 |
| 评估与严重性定级 (CVSS) | 7 天 |
| 发布补丁或决定不予修复 | 严重漏洞 30 天，其他情况 90 天 |

每个阶段我们都会通知您；如果报告被拒绝，也会说明具体原因。

#### 报告需包含的内容

- 应用版本、Android 版本及设备型号；
- 准确且最简化的复现步骤；
- 预期行为与实际行为的对比；
- 如有可能，请提供录屏或截图 — **切勿**包含真实个人数据（电话号码、姓名或通讯录截图）。

#### 协调披露

我们要求在任何公开披露前保留 **90 天** 的窗口期（若补丁提前发布则可缩短）。除非要求匿名，否则报告者将在版本说明中获得致谢。

本项目不提供经济奖励：这是一个无收入的志愿开源项目。

### 安全范围

本应用防范的对手并非远程黑客，而是**状态不佳时的你自己**。其安全模型是一道“护栏”，而非“保险库”。因此，我们关注的漏洞是在**不知道密码的情况下**绕过限制的行为。

#### 范围内

| 主题 | 有效漏洞示例 |
| ---- | ------------ |
| 密码绕过 | 未输入密码即中止当前时段、删除白名单联系人或修改保护设置 |
| 哈希缺陷 | 可逆哈希、可预测的盐值（Salt）、非常量时间比较，或在任何位置以明文存储密码 |
| 锁定与冷却时间 | 在多次尝试失败后绕过锁定机制（如重启设备、修改系统时间、部分重装） |
| 时间段控制 | 在非激活时段拦截来电，或在激活时段未能拦截来电（下文所述的失效开放机制除外） |
| 紧急号码 | 拦截紧急呼叫号码，或将测试呼叫路由至真实紧急服务 |
| 白名单联系人 | 突破 3 个联系人的上限，或在未获授权的情况下访问通讯录 |
| 勿扰模式（可选） | 时段结束后仍未关闭勿扰过滤器、覆盖用户原有的勿扰设置，或在关闭该选项时修改了系统勿扰状态 |
| 数据泄露 | 将应用数据写入私有存储之外、未声明的云备份或发起任何网络请求 |
| 权限提升 | 导出的组件（`BootReceiver`、服务、Activity 或 Provider）允许其他应用禁用保护 |
| 密钥泄露 | 提交到此仓库中的 API 密钥、密码或令牌 |

#### 范围外

- **已 Root 的设备或已授权 USB 调试：** Android 沙盒已不再提供隔离保护，这不属于应用漏洞。
- **知道你密码的人：** 这本就是应用的正常使用方式。
- **对已解锁设备的物理访问：** 退出应用、在 Android 设置中清除应用数据或撤销权限属于用户主动操作，而非漏洞绕过。
- **失效开放（Fail-open）机制：** 发生错误或超时时，允许来电通过。这是**刻意设计**的——宁可放行一通电话，也绝不阻断紧急求助。任何要求改为“失效关闭（Fail-closed）”的报告均会被拒绝。
- **拦截 WhatsApp / VoIP 通话：** 目前不在支持范围内，不属于功能退化。
- 对本应用无实际可证明影响的第三方依赖漏洞。
- Debug 调试版 APK 缺少正式签名、证书或反逆向加固。

---

<a id="हिन्दी"></a>
## हिन्दी — सुरक्षा नीति

### समर्थित संस्करण (Supported Versions)

पैकेज का नाम बदलने के बाद प्रकाशित केवल उन्हीं संस्करणों का रखरखाव किया जाता है।

| संस्करण | समर्थित             | नोट्स |
| ------- | ------------------ | ----- |
| 1.8.x   | :white_check_mark: | पैकेज `com.instantpause.app` — नवीनतम रिलीज़ (Android 17 / SDK 37, बिना वॉचडॉग वाली संरचना) |
| 1.7.x   | :x:                | पैकेज `com.instantpause.app` — 1.8.x पर अपडेट करें |
| 1.6.x   | :x:                | पैकेज `com.instantpause.app` — 1.8.x पर अपडेट करें |
| 1.5.x   | :x:                | पैकेज `com.instantpause.app` — 1.8.x पर अपडेट करें |
| 1.4.x   | :x:                | पैकेज `com.instantpause.app` — 1.8.x पर अपडेट करें |
| 1.3.x   | :x:                | पैकेज `com.cooldown.app`, प्रतिस्थापित — 1.4.x या बाद के संस्करण में अपडेट संभव नहीं |
| < 1.3   | :x:                | अप्रचलित (Obsolete) |

किसी ठीक की गई सुरक्षा खामी को केवल नवीनतम माइनर रिलीज़ में ही शामिल किया जाता है। पुराने संस्करणों को कोई पैच नहीं मिलता: कृपया नवीनतम रिलीज़ इंस्टॉल करें।

### सुरक्षा खामी की रिपोर्ट करना

**सार्वजनिक Issue न बनाएं।** GitHub के निजी रिपोर्टिंग फ़ॉर्म का उपयोग करें:

> **https://github.com/AJANEDOUBY/instant-pause-privacy/security/advisories/new**
>
> *Security* टैब → *Report a vulnerability*

सोर्स कोड सार्वजनिक है (https://github.com/AJANEDOUBY/InstantPause-App), लेकिन निजी रिपोर्टिंग फ़ॉर्म `instant-pause-privacy` रिपॉजिटरी पर उपलब्ध है, जो गोपनीयता नीति के संपर्क बिंदु के रूप में भी कार्य करता है। प्रकाशन तक आपकी रिपोर्ट **निजी** रहती है और केवल लेखक को दिखाई देती है।

यदि आप ईमेल पसंद करते हैं: **janedouby@gmail.com**। ईमेल द्वारा भेजी गई रिपोर्टों को समान गोपनीयता के साथ संभाला जाता है, हालांकि ट्रैकिंग और श्रेय (क्रेडिट) के लिए GitHub को प्राथमिकता दी जाती है।

#### प्रतिक्रिया समय-सीमा

| चरण | लक्षित समय-सीमा |
| --- | -------------- |
| प्राप्ति की सूचना | 72 घंटे |
| मूल्यांकन और गंभीरता (CVSS) | 7 दिन |
| सुधार (पैच), या सुधार न करने का निर्णय | गंभीर खामी के लिए 30 दिन, अन्यथा 90 दिन |

आपको हर चरण पर सूचित किया जाएगा, जिसमें रिपोर्ट अस्वीकार किए जाने पर उसका कारण भी शामिल है।

#### रिपोर्ट में क्या शामिल करें

- एप्लिकेशन और Android का संस्करण, डिवाइस मॉडल;
- पुनरुत्पादन (reproduction) के सटीक और न्यूनतम चरण;
- अपेक्षित बनाम वास्तविक व्यवहार;
- यदि संभव हो तो स्क्रीन रिकॉर्डिंग या स्क्रीनशॉट — **कभी भी** वास्तविक व्यक्तिगत डेटा (फ़ोन नंबर, नाम, या अपनी संपर्क सूची के स्क्रीनशॉट) शामिल न करें।

#### समन्वित प्रकटीकरण (Coordinated Disclosure)

हम किसी भी सार्वजनिक प्रकटीकरण से पहले **90 दिनों** की समय-सीमा का अनुरोध करते हैं, या यदि पैच पहले जारी हो जाता है तो उससे कम। जब तक गुमनामी का अनुरोध न किया जाए, रिपोर्टर को रिलीज़ नोट्स में श्रेय दिया जाता है।

कोई वित्तीय इनाम (बाउंटी) नहीं दिया जाता है: यह एक स्वैच्छिक और गैर-व्यावसायिक परियोजना है।

### कार्यक्षेत्र (Scope)

इस एप्लिकेशन का लक्ष्य कोई बाहरी हैकर नहीं है, बल्कि **एक कठिन दिन पर आप स्वयं** हैं। इसका सुरक्षा मॉडल एक सुरक्षा घेरे (गार्डरेल) जैसा है, न कि तिजोरी जैसा। इसलिए, हमारे लिए वे कमज़ोरियाँ महत्वपूर्ण हैं जो **बिना कोड/पिन जाने** सुरक्षा को दरकिनार करती हैं।

#### कार्यक्षेत्र के भीतर

| विषय | मान्य सुरक्षा खामी का उदाहरण |
| ---- | --------------------------- |
| कोड बायपास | बिना कोड दर्ज किए सक्रिय समय-सीमा को रोकना, अनुमत संपर्क हटाना या सुरक्षा सेटिंग्स बदलना |
| हैशिंग दोष | प्रतिवर्ती हैश, अनुमान लगाने योग्य सॉल्ट, गैर-स्थिर समय तुलना, या कहीं भी सादे पाठ (plaintext) में संग्रहीत कोड |
| लॉकआउट / समय-सीमा | कई विफल प्रयासों के बाद लॉकआउट को बायपास करना (रीबूट, सिस्टम घड़ी बदलना, आंशिक पुनः इंस्टॉलेशन) |
| समय अनुसूची | सक्रिय समय के बाहर कॉल ब्लॉक करना, या सक्रिय समय के दौरान कॉल ब्लॉक न करना (नीचे दिए गए fail-open को छोड़कर) |
| आपातकालीन नंबर | किसी आपातकालीन नंबर को ब्लॉक करना, या परीक्षण कॉल को वास्तविक आपातकालीन सेवा पर रूट करना |
| अनुमत संपर्क | 3 संपर्कों की सीमा से अधिक जोड़ना, या बिना अनुमति के संपर्क सूची तक पहुँचना |
| डू नॉट डिस्टर्ब (वैकल्पिक) | समय समाप्त होने के बाद भी फ़िल्टर सक्रिय रहना, उपयोगकर्ता की मूल DND सेटिंग को बदल देना, या विकल्प बंद होने पर सेटिंग बदलना |
| डेटा लीक | निजी स्टोरेज के बाहर ऐप डेटा लिखना, अघोषित क्लाउड बैकअप, या कोई भी नेटवर्क अनुरोध |
| विशेषाधिकार वृद्धि | कोई निर्यातित घटक (`BootReceiver`, सेवा, एक्टिविटी या प्रोवाइडर) जो किसी अन्य ऐप को सुरक्षा अक्षम करने दे |
| उजागर गोपनीय कुंजी | इस रिपॉजिटरी में सहेजी गई API कुंजी, पासवर्ड या टोकन |

#### कार्यक्षेत्र से बाहर

- **रूट किया गया डिवाइस, या अधिकृत USB डिबगिंग:** Android सैंडबॉक्स अब कुछ भी सुरक्षित नहीं रखता है; यह एप्लिकेशन की खामी नहीं है।
- **कोई ऐसा व्यक्ति जो आपका कोड जानता है:** ऐप इसी तरह काम करने के लिए बनाया गया है।
- **अनलॉक डिवाइस तक भौतिक पहुँच:** ऐप से बाहर निकलना, Android सेटिंग्स से डेटा साफ़ करना या अनुमति रद्द करना उपयोगकर्ता का विकल्प है, बायपास नहीं।
- **Fail-open व्यवहार:** त्रुटि या टाइमआउट होने पर कॉल को जाने दिया जाता है। यह **जानबूझकर** किया गया है — किसी आपातकालीन कॉल को ब्लॉक करने की तुलना में कॉल को जाने देना बेहतर है। Fail-closed की मांग करने वाली कोई भी रिपोर्ट अस्वीकार कर दी जाएगी।
- **WhatsApp / VoIP कॉल ब्लॉक करना:** वर्तमान में समर्थित नहीं है; यह कोई तकनीकी गिरावट (रिग्रेशन) नहीं है।
- बाहरी लाइब्रेरी की वे कमज़ोरियाँ जिनका एप्लिकेशन पर कोई सिद्ध प्रभाव नहीं है।
- डिबग (Debug) APK पर हस्ताक्षर, प्रमाणपत्र या एंटी-रिवर्स सुरक्षा का अभाव।
