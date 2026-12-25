# Instant Pause

[English](README.md) · [Español](README.es.md) · [Français](README.fr.md) · **简体中文** · [हिन्दी](README.hi.md)

> ✅ **Google Play：** Instant Pause 已于 **2026 年 12 月 11 日**上线 Google Play ——
> **1.8.0** 版（versionCode 19），覆盖 178 个国家和地区：
> **https://play.google.com/store/apps/details?id=com.instantpause.app**。签名 APK 仍可
> 在下方下载。

> **原名：CoolDown。** 自 **1.4.0** 版起，应用 ID 为 `com.instantpause.app`：`com.cooldown.app`
> 和 `com.cooldown` 在 Google Play 上已被占用。因此 Android 会将 1.4.0 视为**另一款应用**
> —— 旧版本的数据不会迁移过来。只有内部类名（`CoolDown*`）保留了旧名称。

> **等到明天再打电话。**

Instant Pause 是一款开源 Android 应用，帮助你**抵御冲动的通话**。
在你设定的时段内，每一通拨出的电话都会被拦截，并替换为一个
**感官暂停界面**：先呼吸，平静下来，然后再做决定。

关闭暂停界面并不会拨出电话。在受保护的时段结束之前，通话会一直保持拦截状态；
请在此之后重试。被拦截的通话无法从该界面继续拨出。

不拦截紧急呼叫，不进行监控，也没有服务器：一切都留在你的手机上。

界面提供**英语（默认）、西班牙语、法语、简体中文和印地语**。
可在应用中切换语言 —— **安全标签页 › 应用语言**（Android 13 及以上）—— 或前往
**设置 › 应用 › Instant Pause › 语言**；否则应用会跟随手机语言。

> **当前版本。** Google Play 提供 **1.8.0**（`versionCode 19`）。**1.9.2**（`versionCode 22`，`1.9.2`）
> 已在 GitHub Releases 上发布。它新增了两张 Zen 卡片、可选来电过滤、下文所述的 Zen 退出延迟与范围，以及可打开系统设置的精确闹钟提示；1.9.2 还修正了五种语言中的电池提示文案。

---

## 目录

- [核心理念](#核心理念)
- [功能](#功能)
- [保护锁](#保护锁)
- [工作原理](#工作原理)
- [架构](#架构)
- [技术栈](#技术栈)
- [安装](#安装)
- [Google Play](#google-play)
- [构建](#构建)
- [测试](#测试)
- [权限](#权限)
- [已知限制](#已知限制)
- [路线图](#路线图)
- [隐私](#隐私)

---

## 核心理念

许多电话都拨出于愤怒、疲惫或冲动的一刻 —— 十分钟后便追悔莫及。Instant Pause
并不剥夺你打电话的能力：它在冲动与行动之间**插入一段有意识的延迟**。

三种机制，全部由你掌控：

| 机制 | 作用 |
|---|---|
| **时段** | 按星期几循环重复（例如 22:00 → 07:00） |
| **Zen 模式** | 一次性的 4 至 12 小时保护，轻点一下即可启动 |
| **信任圈** | 始终可以接通的联系人，即使在生效的时段内 |

**紧急号码**（112、15、17、18、19……）**绝不会**被拦截。

---

## 功能

### 🕐 保护时段
- 可在一个或多个星期几上循环重复的时段。
- **跨午夜**场景由原生支持（22:00 → 07:00 覆盖次日清晨，并以起始当天为准）。
- 包含起始边界，不包含结束边界。
- 通过开关即时启用或停用。

### 🧘 Zen 模式
"现在需要暂停一下？"按钮可立即开启 **4、6、8、10 或 12 小时**的保护，
而不会创建永久时段。缩短或停止需要输入代码；启动或延长则不需要。

### 🔇 暂停期间静音（可选）
默认关闭。在安全标签页授予**勿扰模式访问权限**后，Instant Pause
还会在时段或 Zen 模式生效期间将 **WhatsApp、Signal 和 Telegram 的铃声**静音，
并在结束时恢复之前的铃声设置。
- **紧急呼叫和闹钟绝不会被静音**：Android 始终允许它们响铃。
- 如果你在时段内手动关闭勿扰模式，应用**不会**在时段结束前重新开启它：
  它尊重你的决定。
- 如果访问权限被撤销，应用会如实说明，而不是假装一切正常。

### 📵 两张 Zen 卡片与来电（1.9.0，可选）

1.9.0 版将 Zen 界面分成**两张不同的卡片**，它们共享同一到期时间、同一勿扰模式所有者和同一转换闹钟：

| 卡片 | 含义 |
|---|---|
| **Mode Zen — je préfère attendre avant d'appeler** | 拦截你自己拨出的电话（原有行为） |
| **Appels entrants — contacts autorisés seulement** | 在 Zen 截止时间运行期间拒绝来电 |

第二张卡片只在你点击它时才请求两项内容，绝不在启动时请求：

- **通话筛选**角色（`ROLE_CALL_SCREENING`、`BIND_SCREENING_SERVICE`）—— Android 在响铃期间
  绑定 `ZenCallScreeningService`，让应用可以放行或拒绝来电；
- **`READ_CONTACTS`** —— 没有该权限，Android 不会把通讯录中已存号码的来电交给筛选应用。
  查询在通话期间于内存中进行；通讯录绝不会被复制、建立索引、存储或传输。

两者都是可选的，也可撤销。没有它们，第一张卡片及其他功能继续正常工作。
紧急号码和三位信任联系人始终会被放行（任何错误或疑问时均放行），被拒绝的来电会写入本地拦截日志。
由于 Android 在 Zen 期间将 `Do Not Disturb` 设为 `PRIORITY`，快捷设置磁贴亮起属于正常现象 ——
应用会在截止时间恢复之前的过滤器。

### 🔒 Zen 承诺与范围（1.9.0）

点击任意时长按钮会打开一个对话框，其中有两个选择：**何时可以退出**
（立即 / 30 分钟 / 2 小时 / 直到 Zen 结束 —— 默认选中 30 分钟）以及 **Zen 保护什么**
（外拨通话 / 来电 / 两者 —— 默认选中外拨通话）。在所选延迟期间，即使输入代码也无法停止
或缩短 Zen；所选范围的退出控件会被禁用，应用显示 "Exit allowed at HH:mm"。
卸载仍然可行，对话框中也如实说明。不需要任何新权限、角色或服务：这只是应用私有 DataStore
中的本地偏好，与 Zen 截止时间原子地一同写入。一个截止时间、一个勿扰模式所有者、一个闹钟。

### 📇 信任圈（白名单）
**联系人**标签页让你指定最多 **3 位**联系人，他们的来电始终可以接通，
即使正处于保护时段之中。
- 联系人从 Android 通讯录中选取（**+** 按钮）：系统选择器只借出所选条目。
  截至 1.8.0，应用从未请求过 `READ_CONTACTS`；自 **1.9.0** 起，仅当你开启
  来电过滤（见下文）时才会请求该权限，且通讯录只在通话时于内存中查询，
  绝不复制或存储。
- `1 / 3` 计数器会一直显示；达到 3 位时，添加按钮消失。
- 与停用时段一样，**添加或移除**联系人需要输入代码：这是会改变保护状态的操作。
- 比较在 **E.164** 格式下进行，因此 `06 12 34 56 78`、`+33 6 12 34 56 78` 和
  `0033612345678` 会被识别为同一个号码（通过 `libphonenumber`）。
- 被允许的通话**最长为 3 分钟**：一个浮动胶囊会显示"剩余时间"和
  计时器（`2:59 / 3:00`），通知中会重复显示，并在 0:30 和 0:00 时振动提醒。
  倒计时从**接通**时开始（响铃时间不计入通话时长），到 0:00 时，如果已授予
  `ANSWER_PHONE_CALLS` 权限，通话会**自动挂断**。该权限是**可选的**：安装时会请求，
  可以拒绝，之后也可在安全标签页中授予。没有它，3 分钟限制仍会保留为
  视觉提醒（胶囊、通知、振动）。

### 🌬️ 暂停界面
当通话被拦截时，会显示一个全屏界面（即使处于锁屏状态）：
- 动画呼吸圆圈和**同步的轻柔振动**；
- 一句友善的话语，而不是冷冰冰的"通话已拦截"；
- 一个在最初几秒内刻意保持不可用的**关闭**按钮。

### 🔔 单一提醒
当通话被拦截时，会出现**一条**"通话已拦截"通知，并振动一次。
它绝不会重复：通话已经被拒接，每隔 30 秒坚持提醒毫无意义，
只会促使用户关闭应用的通知。轻点（暂停界面）或滑动即可让它消失。

### 📜 历史
每一次决定都会在本地记录：号码、日期、状态
（`已拦截`、`已允许（信任圈）`、`由用户关闭`）。
超过 **90 天**的记录会被自动清除。

### 🔒 保护锁
一个**字母数字代码**（至少 6 个字符，且至少包含一个字母和一个数字）
从应用**首次启动起就是必需的**：无法跳过，之后也无法删除。它可以防止你在冲动之下
关闭保护。只有在**削弱**保护的操作中才会被要求输入 —— 拦截通话或添加时段时绝不会要求。
参见[保护锁](#保护锁)。

### 🛡️ 稳健性
- **没有常驻服务**：拦截不依赖应用保持运行 —— 每次通话时 Telecom 都会冷启动应用。
  系统只调度一个闹钟，位于时段的开始和结束，用于在开启*暂停期间静音*时恢复声音。
- **精确闹钟**：如果 Android 在开启*暂停期间静音*时拒绝精确闹钟，应用内提示会说明原因并打开系统设置；在授权前，声音可能延迟恢复。
- **重启**：设备重启或应用更新后，保护会自动重新生效。
- **故障放行（fail-open）**：任何错误、任何超时或服务进程终止都会让通话正常拨出。
  最坏的情况是"电话拨出去了"，而绝不是"电话丢失了"。

---

## 保护锁

真正的敌人不是攻击者，而是糟糕日子里的**你自己**。因此，保护锁的设计目标是
抵御冲动，而不是守护秘密。

### 必需，而非可选

首次启动时，应用只显示一个界面：**选择代码**。在代码创建之前，
任何时段、任何 Telecom 角色、任何设置都无法访问。1.1.0 版曾将代码设为可选：
你可以先启用保护，然后在从未定义任何代码的情况下将其关闭。这个问题已经修复：
代码在一切之前被冷创建，并且无法再从应用内删除（只能使用旧代码进行**更改**）。

代码在创建时即处于**锁定**状态：即使在创建后的几秒内，停用一个时段也需要
重新输入代码。没有宽限期。

### 哪些操作需要代码

| 操作 | 需要代码 |
|---|---|
| 停用生效中的时段 | ✅ |
| 删除时段（包括进行中的 Zen） | ✅ |
| 更改代码 | ✅ |
| 拦截通话、添加时段、启动 Zen | ❌ |
| 查看历史 | ❌ |

### 存储方式

- **PBKDF2-HMAC-SHA256**，16 字节随机盐，**120,000 次迭代**，256 位。
- 代码**绝不会**以明文写入：DataStore 中只保存盐、哈希和迭代次数。
- 使用恒定时间比较（`MessageDigest.isEqual`）。
- "已解锁"状态**仅存在于内存中**：它会随进程结束而消失，
  并在退到后台 **60 秒**后重置。

### 渐进式延迟

前三次尝试无需等待，之后每次尝试之间依次等待 30 秒、1 分钟、2 分钟、4 分钟……
最长 **15 分钟**。计数器会被持久化保存：杀死应用不会重置它，
重启手机也不会。

### 防卸载：已在 1.7.0 中移除

早期版本使用**设备管理员**（不含任何策略）来延缓冲动的卸载。该功能已在
**1.7.0 中移除**：Google Play 将唯一作用是阻止卸载的设备管理员视为滥用行为，
而它带来的好处最多也只是多两次点击。

现在卸载应用是一个普通的 Android 操作。**1.7.0 不再请求、声明或遗留任何设备管理员。**
对抗冲动的保护存在于代码之中，而不是安装程序里。

> 如果你从 1.6.x 升级而来并曾激活旧的设备管理员，Android 可能仍会在
> *设置 → 安全 → 设备管理应用*中列出 Instant Pause。请在那里停用一次：
> 1.7.0 不再声明它，也无法替你完成这一操作。

### 保护锁不做什么

- 它**不会**阻止启动应用（这是刻意的选择：保护必须始终可查看）。
- 它无法抵御 `adb`、安全模式或清除应用数据。
- 它无法阻止卸载：应用内没有任何机制可以做到。
- **忘记代码 = 无法恢复**：你必须清除应用数据（这也会删除所有时段）
  或卸载应用。

---

## 工作原理

Instant Pause 使用 **Android Telecom** 的 `CallRedirectionService` API，
自 Android 10 起可通过系统角色 `ROLE_CALL_REDIRECTION` 使用。

```mermaid
sequenceDiagram
    participant U as 用户
    participant T as Telecom
    participant S as CallRedirectionService
    participant D as 领域层
    participant P as 暂停界面

    U->>T: 拨出电话
    T->>S: onPlaceCall(handle, account, …)
    Note over S: 紧急呼叫？→ placeCallUnmodified()
    S->>D: ShouldBlockCallUseCase（异步，2 秒超时）
    D-->>S: Allow | Block
    alt Allow
        S->>T: placeCallUnmodified()
    else Block
        S->>T: cancelCall()
        S->>S: 记录日志 + PauseForegroundService + 通知
        S->>P: 暂停界面
    end
```

关键设计要点：

1. **Telecom 回调线程上不执行任何 I/O** —— 决策在
   `CoroutineScope(SupervisorJob + Dispatchers.IO)` 中计算，并设有 2 秒超时。
2. **每通电话只响应一次** —— 每通电话使用一个 `AtomicBoolean` 守卫，
   防止重复响应（重复响应会在 Telecom 侧触发 `IllegalStateException`）。
3. **显式故障放行** —— 每一次失败都会被记录日志，绝不会悄无声息。
4. **在 `decline()` 中同步发送通知** —— Telecom 会在
   `cancelCall()` 之后立即销毁服务；如果使用 `launch()`，它会在执行前就被取消。

---

## 架构

四个层次，领域层不依赖 UI 或 Android。

自 1.8.0 起，**不再运行任何常驻后台服务或看门狗**。一个短生命周期的 `specialUse`
服务负责打开暂停界面，而 `BootReceiver` 与 `AlarmManager` 只在开机时和时段边界
恢复之前的铃声状态。

```
app/src/main/java/com/instantpause/app/
├── CoolDownApplication.kt          # @HiltAndroidApp
├── data/
│   ├── datastore/ProtectionPrefs.kt    # DataStore：Zen、角色、横幅、代码哈希
│   ├── local/                          # Room：实体、DAO、数据库、转换器
│   └── repository/RepositoryImpls.kt   # 实现 + 90 天清理
├── di/                                 # Hilt 模块（DataStore、安全、哈希器、时钟）
├── domain/
│   ├── model/Models.kt                 # Schedule、WhitelistEntry、BlockedLog
│   ├── dnd/                            # 时段内可选的勿扰模式
│   ├── language/                       # 应用语言（LocaleManager）+ 支持的语言标签
│   ├── pause/PauseMessagePolicy.kt     # 用户暂停语句：去除空白、长度上限
│   ├── phone/                          # PhoneNumberAnalyzer（接口）+ 实现
│   ├── protection/ProtectionState.kt   # 唯一事实来源：时段还是 Zen 生效？
│   ├── repository/Repositories.kt      # 契约
│   ├── security/                       # PassphrasePolicy、PBKDF2、延迟、AppLockManager
│   └── usecase/ShouldBlockCallUseCase.kt  # 核心逻辑：Allow / Block
├── system/
│   ├── CoolDownCallRedirectionService.kt  # Telecom 拦截
│   ├── PauseForegroundService.kt          # 从后台打开界面
│   ├── ProtectionAlarmScheduler.kt        # 时段边界的一个闹钟（声音）
│   ├── ProtectionAlarmReceiver.kt         # 在时段开始/结束时唤醒
│   ├── ProtectionAlertNotifier.kt         # 通知渠道 + 通知
│   └── BootReceiver.kt                    # 重启 / 更新后
└── ui/
    ├── main/      # 主页、帮助横幅、角色激活
    ├── schedule/  # 时段 + 历史（Compose）
    ├── security/  # 保护锁：代码、延迟
    ├── pause/     # 感官暂停界面
    ├── logs/      # 详细日志
    └── theme/     # Material 3
```

**业务决策**（`ShouldBlockCallUseCase`）：

```
紧急呼叫？              → Allow(EMERGENCY_NUMBER)   // 绝不拦截
保护未生效？            → Allow(PROTECTION_INACTIVE)
在信任圈中？            → Allow(WHITELISTED)        // 优先于 Zen 和时段
其他情况                → Block(EMERGENCY_MODE | SCHEDULE_WINDOW)
错误 / 超时             → Allow(FAIL_OPEN)
```

---

## 技术栈

| 类别 | 选择 |
|---|---|
| 语言 | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3（BOM 2026.02.01） |
| 依赖注入 | Hilt 2.60.1（KSP） |
| 本地数据库 | Room 2.8.5 |
| 偏好设置 | DataStore Preferences 1.2.1 |
| 电话号码 | libphonenumber 9.0.41 |
| 构建 | AGP 9.4.1 · JDK 17 |
| SDK | `minSdk 29`（Android 10）· `targetSdk 37` |

无网络依赖，无分析统计，无账号。

---

## 安装

### 下载

最新的签名 APK 可在 **[Releases](../../releases/latest)** 中获取：

**[⬇ InstantPause-1.9.2](../../releases/download/v1.9.2/InstantPause-1.9.2.apk)** - 6.8 MB · Android 10+

上一版本是 **[⬇ InstantPause-1.9.1](../../releases/download/v1.9.1/InstantPause-1.9.1.apk)** - Android 10+。
两者使用相同的包名 `com.instantpause.app` 和相同的签名密钥，因此 1.9.2 可直接覆盖安装
1.8.0、1.9.0 或 1.9.1 并保留你的数据。Debug 构建使用 `com.instantpause.app.debug`，可以共存。

> 1.8.0 已在 **Google Play 上线**。其签名 APK 也已附在 `v1.8.0` 发布页中，仍是直接下载渠道。

Google Play：**https://play.google.com/store/apps/details?id=com.instantpause.app**（1.8.0）。

```bash
# 校验下载文件的完整性
sha256sum InstantPause-1.9.2.apk
sha256sum InstantPause-1.9.1.apk
# 001642cdb50e8c8832098b443976a025a7a917a6dfb80ea17c016e914e694c5b
# 6418a6329d88eff668208588aa92ae5698681c10ebfb5f2ce8ce77d8c7aa695a
```

> 🔄 **1.4.0 中已更改包名**：1.3.x 及更早版本使用
> `com.cooldown.app`。Android 无法从一个包切换到另一个包：要安装
> 1.4.0，**请先卸载旧版本**（在安全标签页中停用其设备管理员）。
> 代码、时段和允许的联系人都需要重新创建。

> ⚠️ 如果已经安装了 **debug** 版本，请先卸载它：两者签名不同，
> Android 会拒绝更新（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`）。
> debug 包名为 `com.instantpause.app.debug`。

> 🛡️ 某些预装杀毒软件（itel、Infinix 等设备上的 AVG/Avast）会对任何
> 非 Play Store 渠道安装的 APK 显示"可疑应用"。这是基于**来源**的启发式判断，
> 而非对代码的分析：请不要点击"删除"。

### 要求
- Android **10（API 29）** 或更高版本。
- 厂商必须提供**通话重定向**角色
  （几乎所有设备都支持，但在深度定制的分支系统上不作保证）。

### 步骤
1. 安装 APK（发布版或本地构建版）。
2. 打开应用 → **选择你的保护代码**。它是必需的：此界面无法
   跳过，且之后无法再删除代码。
3. 授予**拨打和管理电话**权限：正是它允许在 3 分钟时切断通话。
   此步骤是必需的 —— 没有它，被允许的联系人可能让你在电话上聊上一个小时。
4. 接受**通话重定向**角色。
5. 允许**全屏显示**（Android 14+）：Android 设置会自动打开。
   此步骤**只提供一次**，且不会阻塞流程 —— 没有它，
   暂停界面会以一条可点击的普通通知形式出现。
6. 授予其余权限：
   - **通知**（Android 13+）—— 用于拦截提醒；
   - **显示在其他应用上层** —— 用于暂停界面。
7. 创建一个时段（或启用 Zen 模式），并用一个中性号码进行测试。

---

## Google Play

Instant Pause 已于 **2026 年 12 月 11 日**在 **Google Play 上线**，版本 1.8.0
（versionCode 19），覆盖 **178 个国家和地区**：
**https://play.google.com/store/apps/details?id=com.instantpause.app**。应用以标识符
**`com.instantpause.app`** 发布 —— 应用在 Play 管理中心创建后，该标识符不可更改。

| 项目 | 值 |
|---|---|
| 标识符 | `com.instantpause.app`（debug：`com.instantpause.app.debug`） |
| 上传格式 | **`.aab`**（`gradlew :app:bundleRelease`） |
| 目标 | `targetSdk 37`、`minSdk 29` |
| 签名 | 发布密钥库；随后由 Play 应用签名管理分发密钥 |
| 数据收集 | **无**（参见[隐私](#隐私)） |
| 隐私政策 | **https://ajanedouby.github.io/instant-pause-privacy/** |

首次发布时，Play 管理中心要求以下内容（均已完成）：

1. 一个公开的**隐私政策 URL** —— 已完成：
   **https://ajanedouby.github.io/instant-pause-privacy/**（公共仓库
   [`instant-pause-privacy`](https://github.com/AJANEDOUBY/instant-pause-privacy) 的 GitHub Pages，
   由 [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) 生成，同时也以
   [Markdown](https://ajanedouby.github.io/instant-pause-privacy/PRIVACY_POLICY.md) 形式提供）；
2. **数据安全**表单 —— 这里一切都在本地："未收集任何数据"；
3. **敏感权限的用途说明**，在提交时填写：
   - `ANSWER_PHONE_CALLS`：在与允许的联系人通话 3 分钟时挂断；
   - `specialUse` 前台服务：短暂显示暂停界面和通话计时器；
   - `USE_FULL_SCREEN_INTENT`：在锁屏上方显示暂停界面；
4. **前台服务**使用声明（单独的表单）。

> ⚠️ Play 审核才是摩擦点，而不是代码：`ANSWER_PHONE_CALLS` 是审查最严格的
> 权限之一。GitHub 仓库仍然是签名 APK 的分发渠道，
> 独立于应用商店。

---

## 构建

```bash
# 克隆
git clone https://github.com/AJANEDOUBY/InstantPause-App.git
cd InstantPause-App

# Debug APK
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# 单元测试
./gradlew :app:testDebugUnitTest
```

在 Windows 上：`gradlew.bat`。

`local.properties` 文件（SDK 路径）不纳入版本控制 —— Android Studio 会自动
生成它，或手动设置 `sdk.dir=/path/to/Android/Sdk`。

### 发布版本

`release.ps1` 脚本将一切串联起来：测试、发布构建（R8）、签名、
校验、git 标签，以及以 APK 作为附件的 GitHub 发布。

```powershell
# 完整的试运行，不打标签也不发布
.\release.ps1 -DryRun

# 使用自定义发布说明
.\release.ps1 -Notes .\notes-1.8.0.md
```

如果已设置签名凭据（见下文），Gradle 会直接生成已签名的 APK：
脚本会对其进行校验，而不是重新签名。否则，它会生成未签名的 APK，
由脚本自行使用密钥库进行 zipalign 和签名。

若要上传到 Google Play，还需生成 bundle：

```bash
./gradlew :app:bundleRelease
# → app/build/outputs/bundle/release/app-release.aab
```

### 签名：仓库中不保存任何密钥

`app/build.gradle.kts` **不包含任何**密码：该文件纳入版本控制。签名凭据
从 `local.properties`（被 git 忽略）读取，若没有则从环境变量读取
—— 便于 CI 使用。

```properties
# local.properties —— 切勿提交（已在 .gitignore 中）
signing.storeFile=keystore/cooldown-release.jks
signing.storePassword=…
signing.keyAlias=cooldown
signing.keyPassword=…
```

等价的变量：`SIGNING_STORE_FILE`、`SIGNING_STORE_PASSWORD`、`SIGNING_KEY_ALIAS`、
`SIGNING_KEY_PASSWORD`。

没有这些值（或没有密钥库）时，构建**不会中断**：
`assembleRelease` 会生成未签名的 APK，然后由 `release.ps1` 使用
`keystore/cooldown-release.jks` 对其签名。

> ✅ 直到提交 `2fe34c4` 之前，密码都以明文形式出现在 `app/build.gradle.kts` 中。
> 它已于 2026 年 11 月 7 日**轮换**，公开历史也在 2026 年 11 月 8 日
> 使用 `git filter-repo` 被**重写**。旧值已作废：它不再能打开密钥库，
> 且 Play 应用签名未受影响。操作流程以及 GitHub 缓存残留的注意事项参见
> `docs/KEYSTORE.md`。

要求：

- `keystore/cooldown-release.jks` 中的**密钥库**（参见 `.gitignore`：此文件
  **绝不能**提交）；
- `$env:GITHUB_TOKEN` 中的 **GitHub 令牌**，或已在 git
  凭据管理器中注册的凭据（`git credential approve`）。

创建的标签为 `v<versionName>`；每次发布前必须在
`app/build.gradle.kts` 中递增 `versionName`/`versionCode`。

---

## 测试

174 个单元测试覆盖业务逻辑，运行时无任何 Android 依赖：

| 测试套件 | 覆盖范围 |
|---|---|
| `ScheduleTest`（11） | 时段、包含/排除边界、星期、跨午夜 |
| `ScheduleViewModelTest`（7） | Zen 模式不创建时段、时长钳制、缩短需要代码 |
| `ShouldBlockCallUseCaseTest`（8） | 紧急呼叫、Zen 模式、时段、信任圈、过期、默认地区 |
| `EmergencyNumberMatcherTest`（6） | 112/15/17/18/19、分隔符、普通号码、地区回退 |
| `DndControllerTest`（12） | 保存先前的过滤器、手动关闭后不重新应用、结束时恢复 |
| `PauseMessagePolicyTest`（4） | 空白输入、去除首尾空白、长度上限、保留普通语句 |
| `ProtectionPrefsTest`（3） | 存储的暂停语句、规范化、清除后返回默认值 |
| `BlockStatusConvertersTest`（2） | Room ↔ `BlockStatus` 映射、未知值 |
| `PassphrasePolicyTest`（7） | 长度、字母 + 数字、规范化、重音符号 |
| `PassphraseHasherTest`（7） | 确定性、盐、正确/错误代码、损坏的哈希 |
| `LockoutPolicyTest`（4） | 免费尝试、翻倍、15 分钟上限、计数器 |
| `AppLockManagerTest`（20） | 生命周期、代码创建即锁定、重启、持久化延迟、60 秒重新锁定、更改/移除、存储失败 |
| `CallTimerTextTest`（3） | `2:59 / 3:00` 格式、两位数秒、无论区域设置均使用拉丁数字 |
| `LanguageTagsTest`（5） | `fr-FR`/`es-419`/`FR`、不支持的语言回退到手机语言 |
| `OnboardingStageTest`（11） | 步骤顺序：代码 → 挂断 → 角色 → 全屏 → 应用 |
| `ExactAlarmNoticeTest`（4） | 精确闹钟提示：API 31+、勿扰开启、缺少权限，其余情况隐藏 |
| `ExampleUnitTest`（1） | 测试运行器的基本检查 |

合计 **174 个测试**（上表列出的是历史测试套件；1.8.0/1.9.0 的新增测试覆盖勿扰边界、通话筛选策略、Zen 退出延迟、Zen 范围及紧急号码匹配；1.9.1 新增精确闹钟提示测试，1.9.2 修正电池提示文案）。

```bash
./gradlew :app:testDebugUnitTest
# → app/build/reports/tests/testDebugUnitTest/index.html
```

该用例依赖 `PhoneNumberAnalyzer` 接口（而非 Android
实现），因此可以使用内存中的伪实现来运行。

> 涉及 Telecom 的场景（真实拦截、前台服务、通知）
> 必须在**实体设备**上验证：模拟器并不总是提供
> `ROLE_CALL_REDIRECTION` 角色。

---

## 权限

| 权限 | 原因 |
|---|---|
| `BIND_CALL_REDIRECTION_SERVICE` | 访问 Telecom 流程（通过系统角色授予，而非由用户授予） |
| `BIND_SCREENING_SERVICE` *(1.9.0)* | 通话筛选角色：Zen 模式生效期间允许或拒绝来电 |
| `READ_CONTACTS` *(1.9.0，可选)* | 让 Android 将来电中的已存联系人转交给筛选服务 —— 仅在通话时于内存中查询 |
| `POST_NOTIFICATIONS` | 单次拦截提醒 |
| `VIBRATE` | 暂停界面上的触觉反馈 |
| `SYSTEM_ALERT_WINDOW` | 在拨号界面之上显示暂停界面 |
| `USE_FULL_SCREEN_INTENT` | 在锁屏上显示 —— Android 14+ 安装时提供一次（不阻塞） |
| `RECEIVE_BOOT_COMPLETED` | 重启后重新启用保护 |
| `SCHEDULE_EXACT_ALARM` | 在时段开始/结束时唤醒以恢复声音（仅在开启*暂停期间静音*时使用；应用内提示可打开精确闹钟设置，仍被拒绝时回退为非精确闹钟） |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | 暂停界面和通话计时器（短生命周期，无常驻服务） |
| `ANSWER_PHONE_CALLS` | 在与允许的联系人通话 3:00 时挂断 —— 可选，可稍后从安全标签页授予 |
| `ACCESS_NOTIFICATION_POLICY` | 可选：在时段内开启勿扰模式（在安全标签页中授予，默认关闭） |

---

## 已知限制

- **不覆盖 VoIP 通话**（WhatsApp、Signal、Messenger、Telegram）—— *下一个项目，
  超出 1.8.x 的范围*。这些应用不通过 Telecom 拨打电话：它们开启
  自己的音频流，`CallScreeningService` 从不被调用。没有任何 Android API
  允许第三方应用查看或拒接 VoIP 通话。具体而言，在受保护的时段内：
  - WhatsApp 或 Signal 通话会**正常**接通；
  - Instant Pause 看不到它，不会在历史记录中显示，也不会显示
    暂停界面；
  - 只覆盖**传统电话通话**。

  唯一现实可行的方向是一个**无障碍服务**，用于检测通话窗口的打开
  并叠加暂停界面。之所以没有这样做，有三个原因：
  1. 拦截将是**部分且滞后**的：可以在接通前插入一个界面，
     但已经建立的通话无法取消；
  2. "无障碍"权限会授予读取屏幕上**所有**内容的权限，包括消息；
     对于一款主打安心感的应用来说，这种取舍必须由用户明确
     选择，而不是通过更新强加给用户；
  3. 检测依赖于每个应用的措辞和 UI 结构：WhatsApp 或 Signal
     每次改版都会让它失效。

  在此期间，这一范围是公开承认并如实展示的：**应用内通话不会被拦截**。
  参见[路线图](#路线图)。
- **紧急号码**：有意不在范围内，且在开发环境中**无法测试**。
- **3:00 挂断由一项必需权限保证**：`TelecomManager.endCall()`
  是唯一允许第三方应用切断线路的 API，它需要 `ANSWER_PHONE_CALLS`。
  该权限是安装流程的一部分：没有它，应用不会打开
  （否则该限制就只是一句提醒）。一旦授予，通话会在计时器结束时干净地
  切断。挂断后浮动胶囊会自动消失；如果通话从未
  接通（忙线、无人接听），它可能会一直保留到 3 分钟截止时间。
- **角色可被撤销**：如果系统移除了 `ROLE_CALL_REDIRECTION`（例如另一个过滤
  应用、一次更新），保护就会停止；应用会检测到并显示横幅。
- **保护锁可被绕过**：代码保护的是应用的设置，而不是系统。`adb`、
  清除数据、安全模式或从设置中卸载应用仍然可行。参见
  [保护锁](#保护锁)。
- **交互式响应**：一键授权（Telecom 的 `allowInteractiveResponse`）
  尚未实现 —— 拦截是二元的。
- **厂商定制系统**：非常激进的定制层（电池管理、自启动）可能
  **延迟 `BOOT_COMPLETED`**，甚至永远不送达。在这类设备上
  （itel/Transsion、小米、Infinix……），请允许 Instant Pause **自启动**并
  **取消电池限制**。只要缺少省电豁免，应用就会显示琥珀色横幅。
  不过，通话拦截**仍然有效**：Telecom 会在每次通话时冷启动进程。

---

## 路线图

- [ ] 通过 `redirectCall()` 实现交互式响应（允许从暂停界面拨出通话）
- [ ] VoIP 通话拦截：当 WhatsApp/Signal/Telegram 在受保护时段内打开时，
      通过无障碍服务叠加界面（需输入代码或完成呼吸）。
      **已推迟** —— 在编写代码之前需要权衡的取舍参见
      [已知限制](#已知限制)。
- [ ] 首次启动时提供默认时段
- [ ] 信任圈联系人导入
- [ ] 统计（每周避免的通话数）
- [ ] Zen 模式的桌面小组件 / 快捷设置磁贴
- [ ] 仪器化测试（PauseActivity、前台服务）

---

## 隐私

完整政策见 [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md)，并在线发布于
**https://ajanedouby.github.io/instant-pause-privacy/**。

- **无网络连接。** 应用既不包含 HTTP 客户端，也不包含广告 SDK。
- **无账号，无标识符。**
- 时段、信任圈和历史记录保存在应用的私有存储中
  （Room + DataStore）。
- `android:allowBackup="false"`：不进行数据的自动云备份。
- Instant Pause 的通话历史与系统通话记录**相互独立**。

---

## 免责声明

Instant Pause 是一款自律工具，不是医疗设备，也不是家长控制软件。
如果你的困扰与健康有关，它不能替代专业的支持。

在日常依赖它之前，请务必用一个**中性号码**测试应用。
