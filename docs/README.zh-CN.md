<div align="center">

[한국어](../README.md) | [English](README.en.md) | **简体中文** | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [ไทย](README.th.md)

<img src="../res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

**在 Android 设备上通过虚拟蓝牙键盘运行 iPhone 快捷指令，开关个人热点。**

Android 9+ · v3.1.0

[![下载 APK](https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD_APK-3.1.0-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)　[![最新版本](https://img.shields.io/github/v/release/WaraGe/Iphone_Android_Nonstophotspot?style=for-the-badge&label=Latest&color=087B76)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/latest)

</div>

## 主要功能

- **开关热点** — 在主屏幕、桌面小组件或快捷设置磁贴中运行 iPhone 热点快捷指令。
- **自动化** — 按已保存的 Wi-Fi、蓝牙、星期和安静时段条件自动开关。
- **连接热点后自动断开键盘** — 连接到已登记的热点 Wi-Fi 后断开虚拟键盘连接。
- **用量统计** — 月度用量、CSV 导出、连接时间与速度图表。
- **外观与备份** — 白色/黑色主题、图标与字体、小组件样式和设置备份。
- **应用内更新** — 在更新页面检查并安装新版本。

## 支持环境

| 项目 | 说明 |
| --- | --- |
| Android 设备 | Android 9 及以上，支持蓝牙虚拟键盘(HID)的手机或平板 |
| iPhone | 支持个人热点的套餐、快捷指令 App、完整键盘访问 |
| 连接 | 两台设备通过蓝牙配对 |

<a id="setup"></a>

## 安装与使用

1. **在 iPhone 添加快捷指令** — 打开下面的链接，分别添加[开启热点](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)和[关闭热点](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)快捷指令。
2. **蓝牙配对与安装** — 两台设备通过蓝牙配对后，在 Android 设备上安装 [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)。在 PadLink 中点按**选择 iPhone**，选择你的 iPhone，等待显示**虚拟键盘已连接**。
3. **在 iPhone 注册按键** — 在 iPhone 打开**设置 → 辅助功能 → 键盘与输入 → 完整键盘访问**，在**命令 → 快捷指令**中选择快捷指令，然后在等待按键的界面按下 PadLink 的按钮。

   | PadLink 按钮 | 发送按键 | 要注册的快捷指令 |
   | --- | --- | --- |
   | 开启热点 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 个人热点开 |
   | 关闭热点 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 个人热点关 |

4. **日常使用** — 在主屏幕、桌面小组件或快捷设置磁贴中按下**开/关**，热点开启后在 Android 的 Wi-Fi 列表中选择 iPhone。

## 更新记录

[GitHub Releases](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) — 各版本变更与旧版 APK

<details>
<summary><b>权限说明</b></summary>

| 权限 | 用途 |
| --- | --- |
| 附近设备(蓝牙) | 将 iPhone 连接为虚拟键盘 |
| 位置 | 读取 Wi-Fi 名称(连接热点后自动断开、Wi-Fi 自动化) |
| 通知 | 保持前台连接并显示状态 |
| 互联网 | 检查更新并下载 APK |

</details>

<details>
<summary><b>详细设置与注意事项</b></summary>

- **自己创建快捷指令** — 在 iPhone 的**快捷指令** App 中添加‘设定个人热点’动作，设为**开启**并保存为‘个人热点开’，设为**关闭**并保存为‘个人热点关’。
- **小组件与快捷设置磁贴** — 磁贴第一次请求开启，之后请求上一次成功命令的相反操作。如果在 iPhone 上直接改变了状态，请在小组件上按下想要的操作。
- **自动化** — 在**设置 → 行为 · 自动化 → 智能**中设置家庭/公司 Wi-Fi、车载蓝牙、星期和安静时段。
- **连接热点后自动断开键盘** — 在**热点 → 连接热点时自动断开键盘 → 选择 Wi-Fi**中连接 iPhone 热点后点按**登记当前 Wi-Fi**。名称一致并获取到 IPv4 地址时，只断开虚拟键盘连接。不保存密码。
- **熄屏时保持连接** — 熄屏时连接经常断开，请开启**设置 → 行为 · 自动化 → 保持智能锁连接**(默认关闭)。
- **应用内更新** — 在更新页面检查并安装新版本。首次需要在系统设置中允许‘安装未知应用’。
- 应用无法确认 iPhone 是否真的执行了发送的按键。锁屏状态下执行或自动连接 Wi-Fi 均不保证。
- **从 1.x 升级** — 签名不同，需要卸载应用。请先用**设置 → 行为 · 自动化 → 设置备份 → 导出**备份。卸载后应用数据会被清除。

</details>

<details>
<summary><b>故障排查</b></summary>

- **按键已注册但热点没有变化** — 解锁 iPhone 并在主屏幕测试。确认完整键盘访问已开启，并在快捷指令 App 中直接运行是否正常。
- **iPhone 出现蓝色边框或屏幕键盘消失** — 蓝色边框是完整键盘访问的焦点提示。输入不便时可在 PadLink 中关闭键盘。
- **找不到 iPhone 或连接断开** — 检查附近设备权限与蓝牙配对。切换过页面时重新打开 PadLink，点按**立即连接**或**选择 iPhone**。其他虚拟键盘 App 或外接键盘可能冲突。

</details>

<details>
<summary><b>开发 · 自行编译</b></summary>

需要 JDK 17、Android SDK Platform 35、Build Tools 35.0.0 和 zip。请在 Linux 或 Bash 环境运行。

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

自行签名编译的 APK 与官方版本签名不同，无法覆盖安装。仓库不包含签名私钥。

- 包名：`com.ukbuild.padlink` · 版本 3.1.0 (versionCode 51)
- APK：[PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</details>
