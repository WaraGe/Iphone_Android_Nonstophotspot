<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 2.1.0

**在安卓手机或平板上开关 iPhone 个人热点。**

Android 9+　·　[2.1.0 · 正式发布](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v2.1.0)

[![下载 APK](https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD_APK-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk)

</div>

> **1.x 用户请先截图保存设置。** 签名密钥已更换，需要卸载一次旧版 PadLink 后再安装 2.1.0。卸载会清除应用数据。保留 iPhone 快捷指令，在安卓上重新授权并选择设备和 Wi-Fi。

<div align="center">

[![开启热点](docs/shortcut-zh-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![关闭热点](docs/shortcut-zh-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="开启热点 QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="关闭热点 QR"></a></p>
<p align="center"><sub>开启热点　　·　　关闭热点<br>使用 iPhone 相机扫描二维码。</sub></p>

[首次设置](#setup) · [快捷键](#keys) · [常见问题](#help) · [更新记录](#changes) · [自行构建](#build)

</div>

从 Lab 迁移时，在设置的自动化与计划页面导出 JSON 设置，关闭自动化并断开键盘。在正式版中恢复设置，重新选择设备和 Wi-Fi，确认正常后再卸载 Lab。

<a id="changes"></a>

## PadLink 2.1.0 · 应用更新

2.0.x 可直接更新。在智能自动化中手动选择家、公司、外出或车辆，设置充电、低电量（≤20%）、蓝牙及应用条件。授权使用情况访问后，在解锁时本地检查。仅此规则开启的热点才会在离开约30秒并确认 Wi-Fi 后请求关闭。新增每日提醒、速度和七日统计，仅估算默认热点监测时段内的设备总流量。支持底栏和小组件背景调整、连接恢复、脱敏诊断和令牌更换。改进备份检查、手动更新和下载进度。

从 2.0 起，启动时自动检查更新。点击更新并在安卓安装界面确认。可在更新页关闭自动检查。

- 主页按连接状态提示下一步。小组件可显示连接时长和设备总流量估算值。
- 在**设置 → 行为 · 自动化 → 智能**中管理网络、息屏关闭、暂停和自动开启限制。在**计划与联动**中设置每周计划、JSON 备份及 Tasker/MacroDroid 联动。
- 修复键盘停止后自动重连和连接超时问题。锁屏时可通过通知重试关闭。

<img src="docs/v210/home.jpg" width="23%" alt="PadLink · home"> <img src="docs/v210/rules.jpg" width="23%" alt="PadLink · rules"> <img src="docs/v210/widget.jpg" width="23%" alt="PadLink · widget"> <img src="docs/v210/update.jpg" width="23%" alt="PadLink · update">

[PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) · `com.ukbuild.padlink` · 40 · [JSON](update-v2.json)

SHA-256 `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948`

<details>
<summary>历史版本</summary>

## 1.6.0 · 在最近任务中隐藏 PadLink

**设置 → 行为 · 自动化 → 在最近任务中隐藏 PadLink**

清理最近任务时，如果容易误划关闭 PadLink，可以开启此选项。此功能**默认关闭**。关闭后任务卡片会重新显示，桌面图标不受影响。

无需新增权限。隐藏卡片并不能保证应用持续在后台运行。如果设备不支持，应用会提示并自动关闭开关。

<img src="docs/160/zh.jpg" width="320" alt="在最近任务中隐藏 PadLink">

[更新说明](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.6.0)

<details>
<summary>历史版本</summary>

## 1.5.0 · 息屏时保持蓝牙连接

**设置 → 行为 · 自动化 → 保持智能解锁连接**

请先选择 iPhone。仅当息屏后虚拟键盘经常断开时才需要开启。此选项**默认关闭**，连接稳定时请保持关闭。

每 20 秒发送一次空键盘报告，断开后按 3、10、30 秒的间隔尝试重连。此功能不会解锁 iPhone。

| 显示 · 主题 | 行为 · 自动化 |
| :---: | :---: |
| ![显示 · 主题](docs/150/zh-display.jpg) | ![行为 · 自动化](docs/150/zh-auto.jpg) |

修复了切换 iPhone 或断开连接时重复注册键盘的问题。更新后会恢复自动化监控和已设置的自动关闭定时器。

[更新说明](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.5.0)

[PadLink 1.4.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.4.0)

## PadLink 1.3.1

- 在**设置 → 自动化**中，可选择在开始充电、亮屏或重启后请求开启热点。请先保存 iPhone 和热点 Wi-Fi。Wi-Fi 断开后也可尝试重新开启热点。
- 可通过通知关闭或重新开启热点，选择在 0.8 秒后重发快捷键，或在发送开启指令的 30 分钟、1 小时或 2 小时后请求关闭。
- 连接诊断显示最近 5 条记录。新增选项仅通知按钮默认开启。省电策略可能导致延迟。

## PadLink 1.3.0

- 支持 Android 9 及以上版本，设备须支持蓝牙 HID 设备模式。
- 可在热点页面允许其他设备搜索本机，最长 300 秒。连接诊断可检查 HID 支持情况、电池优化和通知权限。
- 在设置中启用**自动重连**后，应用在前台意外断连时会尝试重新连接上次的 iPhone，最多 3 次。默认关闭，手动断开后不会重试。

### PadLink 1.2.0

| 液态玻璃 | 经典 |
| :---: | :---: |
| ![液态玻璃](docs/liquid.jpg) | ![经典](docs/classic.jpg) |

- 在**设置 → 快捷操作**中选择液态玻璃或经典设计。经典模式保留玻璃、极简和实色样式。
- 可选择自动、小、中、大四种尺寸。空间不足时，在桌面长按小组件并拖动边框。
- 设置中可预览外观和按钮不透明度。点按顶部打开应用，开关按钮直接发送快捷键。

<details>
<summary>PadLink 1.1.0</summary>


- 默认跟随系统语言，支持韩语、英语、简体中文、日语和俄语，其他语言显示英语。在**设置 → 深色模式**中可切换语言和触感反馈。
- 设置分为显示 · 主题、行为 · 自动化、连接检查、快捷操作四个标签。字体和图标统一放在**主题**中。
- 在**快捷操作**中选择玻璃、极简或实色样式并调整按钮不透明度。透明小组件可直接开关热点，点按 ↗ 即可打开应用。
- **连接**页可查看或清除最近五条操作结果和时间。复制的诊断信息不包含设备地址或 Wi-Fi 名称。
- 更新页可直接查看更新记录。通过上方按钮或二维码添加两条 iPhone 快捷指令。

</details>

</details>

</details>

PadLink 将安卓手机或平板作为**虚拟蓝牙键盘**连接到 iPhone。安卓设备发出组合键后，iPhone 的「全键盘控制」会运行对应的快捷指令。开启热点后，请在安卓设备上选择相应的 Wi-Fi 网络。

| 主页 | 桌面小组件 |
| :---: | :---: |
| ![主页](docs/150/home.jpg) | ![桌面小组件](docs/widget.jpg) |

> [!IMPORTANT]
> 首次使用时，请先在 iPhone 上添加两条快捷指令并绑定按键。PadLink 可以显示按键是否已发出，但无法确认 iPhone 是否执行了指令。你可能需要先解锁 iPhone，或手动连接热点 Wi-Fi。

<details>
<summary>功能与设置</summary>

### 功能一览

应用界面和截图为韩文。底部四个图标从左到右依次为以下功能。

| 标签页 | 主要功能 |
| --- | --- |
| 热点 · 핫스팟 | 选择 iPhone，发送开启或关闭热点的快捷键 |
| 使用指南 · 사용법 | 查看 iPhone 快捷指令和按键绑定教程 |
| 更新 · 업데이트 | 检查并安装新版本，访问开发者主页和项目介绍 |
| 设置 · 설정 | 深色模式、主题、连接和快捷操作 |

点按图标或在底栏左右滑动即可切换页面，长按图标可查看名称。更新图标上的红点表示有新版本。进入更新页还可以访问 [WaraGe 的主页](https://github.com/WaraGe)和[项目介绍](README.zh-CN.md)。

在**设置 → 显示 · 主题 → 图标（아이콘）**中点选图片即可更换桌面图标。对勾表示当前选择。选择**极光互联（오로라 링크）**可恢复默认图标。

**设置 → 显示 · 主题（화면 · 테마）**默认为自动（자동），随系统切换。开启（켜기）或关闭（끄기）可单独设置应用主题，重新打开应用后仍然有效。

在**设置 → 显示 · 主题 → 字体（글꼴）**中选择不超过 32 MB 的 TTF 或 OTF 文件，预览后即可应用。字体仅保存在 PadLink 内，可随时恢复系统默认字体。切换到文件选择器后，可能需要重新连接蓝牙键盘。

发现新版本时，可在弹窗中选择**更新（업데이트）**或**稍后（나중에）**。在应用进程运行期间，同一版本只弹窗一次。

### 记住 iPhone

首次使用时，在热点页选择一次 iPhone。键盘连接成功后，PadLink 会在本地保存这台设备的蓝牙地址和名称。

- 在主页或桌面小组件点按**开启或关闭**时，PadLink 会重新连接已保存的 iPhone，并发送一次对应的快捷键。仅打开应用不会发送按键。
- **直接连接（바로 연결）**只连接键盘，不发送指令。如果已保存的 iPhone 不在配对列表中，请重新选择。
- 进入**设置 → 连接状态（연결 확인）→ 更换设备（기기 변경）**可选择另一台手机。**忘记设备（기억 지우기）**会删除应用保存的手机记录并结束键盘连接，同时保留系统蓝牙配对和已登记的 Wi-Fi。

连接后，请在连接状态页确认是否显示 **단축키 전송 준비 완료**（可以发送快捷键）。O+ Connect 的通知连接和 PadLink 的蓝牙键盘连接相互独立。在应用内切换标签页不会断开键盘。

</details>

<a id="setup"></a>

## 首次设置

| 项目 | 要求 |
| --- | --- |
| 安卓手机或平板 | Android 9 或更高版本，支持蓝牙 HID 设备模式 |
| iPhone | 蜂窝套餐支持个人热点，具备「快捷指令」和「全键盘控制」功能 |

### 1. 添加 iPhone 快捷指令

在 iPhone 上分别打开下面的链接，或用 iPhone 相机扫描安卓设备「使用说明（사용법）」中的两个二维码。已安装的用户可以跳过此步骤。请在[第 3 步](#keys)中单独绑定组合键。

[![开启热点](docs/shortcut-zh-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![关闭热点](docs/shortcut-zh-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<details>
<summary>手动创建</summary>

1. 打开**快捷指令**，点按 **+**，搜索「设置个人热点」。
2. 将操作设为**打开**，命名为「开启热点」。
3. 同样创建一条操作为**关闭**的指令，命名为「关闭热点」。
4. 分别手动运行两条指令，确认 iPhone 个人热点设置中的「允许其他人加入」会相应切换。

</details>

### 2. 将安卓设备连接为蓝牙键盘

1. 通过蓝牙配对两台设备。已配对的设备无需取消配对。
2. 在安卓设备上安装 [PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk)，也可以从[发布页](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v2.1.0)下载。
3. 在 PadLink 中点按**选择 iPhone（아이폰 선택）**，允许「附近的设备」权限。如有需要，再点按一次。
4. 从列表中选择 iPhone，保持应用在前台，直到出现 **가상 키보드 연결됨**（键盘已连接）。

<a id="keys"></a>

### 3. 在 iPhone 上绑定快捷键

在 iPhone 上进入**设置 → 辅助功能 → 键盘与键入 → 全键盘控制**并开启该功能。进入**命令 → 快捷指令**，选择已创建的指令。当 iPhone 等待输入按键时，点按安卓设备上对应的 PadLink 按钮，然后在 iPhone 上点按「完成」。

| PadLink 按钮 | 发送的快捷键 | iPhone 快捷指令 |
| --- | --- | --- |
| 开启 · 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 开启热点 · 개인용 핫스팟 켬 |
| 关闭 · 끄기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 关闭热点 · 개인용 핫스팟 끔 |

如果之前使用 F8，只需将「开启热点」重新绑定为 Ctrl + Shift + 1。已经绑定 1 和 2 的用户无需修改。

### 4. 通过桌面小组件和控制中心操作

进入**设置 → 快捷操作（빠른 실행）**添加小组件和控制中心快捷开关。如果没有弹出添加窗口，请在桌面小组件列表或控制中心编辑页中查找 PadLink。

首次在应用中选择 iPhone 并成功连接键盘后，即可直接发送指令，无需打开应用界面。

- **桌面小组件** — 直接点按开启或关闭。如果旧版小组件仍会打开应用，请移除后重新添加。
- **控制中心快捷开关** — 首次点按请求开启。之后根据上次成功发送的指令交替请求开启或关闭。如果已在 iPhone 上手动切换热点，请用小组件指定所需操作。
- **高亮显示**表示正在处理指令或等待 Wi-Fi 连接，不能据此判断 iPhone 热点是否已开启。
- **等待 Wi-Fi** — 发送开启指令后最多等待 90 秒。连上已登记的网络后，两处的高亮都会消失。等待期间可点按小组件的关闭按钮或控制中心开关来请求关闭。
- **所需权限** — 请打开蓝牙并允许「附近的设备」权限。识别 Wi-Fi 名称需要开启定位并授予精确位置权限。未登记网络或无法读取网络名称时，只显示发送结果。部分设备可能限制后台蓝牙键盘注册。

### 登记热点并自动断开键盘

进入**热点 → 连接热点后自动断开键盘 → 选择 Wi-Fi（Wi-Fi 선택）**，连接 iPhone 的个人热点。首次连接时需要输入热点密码。点按**登记当前 Wi-Fi（현재 Wi-Fi 등록）**并确认名称。PadLink 不保存密码。登记后可通过网络名称旁的开关启用或停用自动断开功能。

开启自动断开功能后，当 Wi-Fi 名称匹配且安卓设备已获得 IPv4 地址时，PadLink 会结束自身的键盘连接。请使用独特的热点名称，因为应用无法区分同名网络。如果已连上热点，可重新连接键盘来发送关闭指令。切到后台可能会结束手动建立的键盘连接。快捷操作服务会在请求结束后注销键盘。

## 应用内更新

从 v2.0 起，应用启动时会检查[版本信息](update-v2.json)。可在更新页关闭自动检查。没有互联网连接时仍可使用蓝牙按钮。

1. 点按新版本横幅或**更新 → 安装更新（업데이트 설치）**。应用内会显示下载进度。
2. PadLink 会核对 SHA-256、包名、版本和签名证书。文件保存在应用专用缓存中。
3. 首次安装时，请在系统设置中为 PadLink 开启「允许来自此来源的应用」，返回后确认安装。如果取消，可点按**继续安装（설치 계속하기）**重试。

<details>
<summary>1.0.0 · 正式发布</summary>

- 主页明确标注「虚拟蓝牙键盘」。使用说明中新增了两条 iPhone 快捷指令的二维码和分享链接。
- 在热点快捷键下方登记 Wi-Fi，并设置连接后自动断开虚拟键盘。升级后保留原有设置。
- 在**设置 → 快捷操作**中添加控制中心快捷开关和桌面小组件。小组件采用透明背景和半透明按钮。

<details>
<summary>历史更新</summary>

- 浅色模式采用「极光互联」图标的天蓝色和薄荷绿，搭配白色卡片和深蓝色文字。
- 连接状态和 iPhone 选择按钮移至顶部。薄荷绿表示**开启**，杏色表示**关闭**。蓝牙设置和断开键盘连接的按钮移至下方。
- 深色模式采用相同布局，原有快捷键保持不变。

- **应用图标** — v1.0 测试版新增默认图标「极光互联」，并保留「蓝色波纹」等原有十款图标。桌面可能需要一点时间才能刷新。
- **弹窗** — 更新、选择 iPhone 和登记 Wi-Fi 的弹窗采用圆角卡片和胶囊按钮，跟随应用主题和字体。更新弹窗同时显示当前版本和新版本。
- **热点控制** — 移除单独的 F8 和 O+ Connect 按钮，统一使用 Ctrl + Shift + 1 和 2。
- **自动重连** — 记住上次成功连接的 iPhone，支持更换设备或清除记录，同时保留系统配对。
- **自动断开键盘** — 连上已登记的热点 Wi-Fi 后可结束键盘连接。
- **连接诊断** — 集中查看权限、蓝牙、配对、设备和键盘注册状态。改进超时提示，通过后台线程发送按键。
- **快捷操作** — 直接通过小组件或控制中心发送指令，两处同步显示 Wi-Fi 等待状态。
- **页面布局** — 精简主页标题和重复按钮。悬浮底栏支持模糊、折射、滑动切换和长按查看标签。
- **主题与字体** — 支持浅色、深色和跟随系统，可预览自定义字体并恢复默认设置。
- **使用帮助** — 内置快捷指令设置教程，提供开发者主页和项目链接。
- **应用内更新** — 通过弹窗和红点提示更新，校验 APK 后打开系统安装界面。自动检查可关闭。

</details>

</details>

<a id="help"></a>

## 常见问题

<details>
<summary><strong>快捷键绑定成功，但热点状态没有变化。</strong></summary>

解锁 iPhone，在主屏幕上测试。确认已开启全键盘控制，并核对快捷键。如果在快捷指令应用中手动执行也失败，请先检查个人热点设置。

</details>

<details>
<summary><strong>iPhone 上出现蓝色边框，或屏幕键盘消失。</strong></summary>

蓝色边框是全键盘控制的焦点提示。可在外观设置中缩短自动隐藏时间。如需使用屏幕键盘，请在 PadLink 中点按「断开键盘」（키보드 종료）。

</details>

<details>
<summary><strong>安卓设备找不到 iPhone 或频繁断开。</strong></summary>

检查「附近的设备」权限和蓝牙配对。切换应用后如果键盘注册失效，请返回 PadLink，点按「直接连接」或「选择 iPhone」。其他虚拟键盘应用或连接到安卓设备的外接键盘也可能造成冲突。

</details>

<a id="build"></a>

## 自行构建

准备 JDK 17、Android SDK Platform 35、Build Tools 35.0.0 和 zip，设置 ANDROID_HOME，然后在 Bash 环境中执行以下命令。

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

自行签名的 APK 如果与官方版本签名不同，就无法直接覆盖安装。仓库中不包含发布用的私钥。

### 发布管理

- 递增 AndroidManifest.xml 中的版本名称和版本号，并更新应用内的版本显示。
- 使用原有证书签名，将 PadLink-2.1.0.apk 上传到 v2.1.0 发布页，并按[发布说明模板](.github/RELEASE_TEMPLATE.md)提供韩语、英语、简体中文、日语和俄语更新记录。
- 核对发布文件后，在 main 分支更新单行 JSON 文件 update-v2.json。versionCode 为递增整数，version 不带 v，sha256 为最终 APK 的小写哈希值。

### 核对安装包

| 项目 | 值 |
| --- | --- |
| 包名 | `com.ukbuild.padlink` |
| APK | [PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) |
| SHA-256 | `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948` |

### 参考资料

[Apple 全键盘控制](https://support.apple.com/zh-cn/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
