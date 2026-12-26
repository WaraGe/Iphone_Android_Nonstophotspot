<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink Lab 2.0.0

[**PadLink Lab 2.0.0 · APK ↓**](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) · [设置与使用](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/blob/lab/README.zh-CN.md#setup) · [GitHub Release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)

Android 9+ · `com.ukbuild.padlinklab` · 37

<img src="docs/lab200/home.jpg" width="29%" alt="PadLink Lab · home"> <img src="docs/lab200/smart.jpg" width="29%" alt="PadLink Lab · smart"> <img src="docs/lab200/schedule.jpg" width="29%" alt="PadLink Lab · schedule">

</div>

**已安装 Lab 2.0.0？** 请手动覆盖安装一次。自构建 37 起，每次启动会自动检查 Lab 更新。点击更新并在 Android 中确认安装。可在更新页关闭自动检查。

可与正式版 1.6.0 共存。请先关闭正式版的自动化和保活并断开键盘，再在 Lab 里重新选择 iPhone 和 Wi-Fi。

- 主页按连接状态提示下一步。小组件可显示连接时长和设备总流量估算值。
- 在**设置 → 行为 · 自动化 → 智能**中管理网络、息屏关闭、暂停和自动开启限制。在**计划与联动**中设置每周计划、JSON 备份及 Tasker/MacroDroid 联动。
- 修复键盘停止后自动重连和连接超时问题。锁屏时可通过通知重试关闭。

[Update](docs/lab200/update.jpg) · SHA-256 `5dc8fb71fa24ece2a4a65b9d116cec8d01ab351842e5e96725ea419e1bebfd3c`

<a id="setup"></a>

## 首次设置

| 项目 | 要求 |
| --- | --- |
| 安卓手机或平板 | Android 9 或更高版本，支持蓝牙 HID 设备模式 |
| iPhone | 蜂窝套餐支持个人热点，具备「快捷指令」和「全键盘控制」功能 |
| 用户实测 | OPPO Pad Mini 搭配 iPhone 16 Pro。不同机型和固件对蓝牙 HID 的支持可能有所不同。 |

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
2. 在安卓设备上安装 [PadLink-Lab-2.0.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk)，也可以从[发布页](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)下载。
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
