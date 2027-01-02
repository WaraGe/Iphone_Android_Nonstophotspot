<div align="center">

[한국어](../README.md) | **English** | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | [日本語](README.ja.md) | [ไทย](README.th.md)

<img src="../res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

**Turn your iPhone's personal hotspot on and off from an Android device using a virtual Bluetooth keyboard and iPhone Shortcuts.**

Android 9+ · v3.1.0

[![Download APK](https://img.shields.io/badge/Download_APK-3.1.0-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)　[![Latest release](https://img.shields.io/github/v/release/WaraGe/Iphone_Android_Nonstophotspot?style=for-the-badge&label=Latest&color=087B76)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/latest)

</div>

## Features

- **Hotspot on/off** — Runs the iPhone hotspot shortcut from the main screen, home widget or Quick Settings tile.
- **Automation** — Turns the hotspot on or off by saved Wi-Fi, Bluetooth, weekday and quiet-hour conditions.
- **Disconnect keyboard on hotspot join** — Drops the virtual keyboard connection when your registered hotspot Wi-Fi connects.
- **Usage** — Monthly usage, CSV export and connection time/speed graphs.
- **Look and backup** — White/black themes, icon and font options, widget styles and settings backup.
- **In-app updates** — Check for and install new versions from the Update tab.

## Requirements

| Item | Details |
| --- | --- |
| Android device | Android 9 or later, phone or tablet with Bluetooth HID (virtual keyboard) support |
| iPhone | A plan that supports Personal Hotspot, the Shortcuts app, Full Keyboard Access |
| Connection | Pair both devices over Bluetooth |

<a id="setup"></a>

## Install and use

1. **Add the iPhone shortcuts** — Open the links below to add the [Hotspot On](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125) and [Hotspot Off](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5) shortcuts.
2. **Pair and install** — Pair the two devices over Bluetooth, then install [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) on the Android device. Tap **Select iPhone** in PadLink, choose your iPhone and wait until **Virtual keyboard connected** appears.
3. **Register keys on the iPhone** — Turn on **Settings → Accessibility → Keyboards & Typing → Full Keyboard Access** on the iPhone, choose a shortcut under **Commands → Shortcuts**, then press the PadLink button on the key-waiting screen.

   | PadLink button | Keys sent | Shortcut to register |
   | --- | --- | --- |
   | Hotspot On | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | Personal Hotspot On |
   | Hotspot Off | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | Personal Hotspot Off |

4. **Daily use** — Tap **On/Off** on the main screen, home widget or Quick Settings tile, then pick the iPhone from the Android Wi-Fi list once the hotspot is on.

## Changelog

[GitHub Releases](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) — changes and previous APKs

<details>
<summary><b>Permissions</b></summary>

| Permission | Purpose |
| --- | --- |
| Nearby devices (Bluetooth) | Connect the iPhone as a virtual keyboard |
| Location | Read the Wi-Fi name (auto-disconnect, Wi-Fi automation) |
| Notifications | Keep the foreground connection and show its status |
| Internet | Check for updates and download the APK |

</details>

<details>
<summary><b>Settings and notes</b></summary>

- **Build the shortcuts yourself** — In the iPhone Shortcuts app, add the ‘Set Personal Hotspot’ action set to **On** as ‘Personal Hotspot On’, and set to **Off** as ‘Personal Hotspot Off’.
- **Widget and Quick Settings tile** — The tile asks to turn the hotspot on first, then requests the opposite of the last successful command. If you changed the state on the iPhone, use the widget button you want.
- **Automation** — Under **Settings → Behavior · Automation → Smart**, set home/work Wi-Fi, car Bluetooth, weekdays and quiet hours.
- **Disconnect keyboard on hotspot join** — Under **Hotspot → Disconnect keyboard when hotspot connects → Select Wi-Fi**, join the iPhone hotspot and tap **Register current Wi-Fi**. When the registered name matches and the device gets an IPv4 address, only the virtual keyboard connection is closed. The password is not stored.
- **Keep the connection with the screen off** — If the connection drops when the screen turns off, enable **Settings → Behavior · Automation → Keep smart lock connection** (off by default).
- **In-app updates** — Check and install new versions from the Update tab. On first use, allow ‘Install unknown apps’ in system settings.
- The app cannot confirm that the iPhone actually ran the key it received. Running while locked and automatic Wi-Fi joining are not guaranteed.
- **Upgrading from 1.x** — The signing key changed, so the app must be uninstalled. Back up first with **Settings → Behavior · Automation → Settings backup → Export**. Uninstalling clears app data.

</details>

<details>
<summary><b>Troubleshooting</b></summary>

- **Keys register but the hotspot does not change** — Unlock the iPhone and test on the home screen. Check that Full Keyboard Access is on and that the shortcut works when run directly in the Shortcuts app.
- **A blue outline appears or the on-screen keyboard disappears** — The outline is the Full Keyboard Access focus indicator. If typing is inconvenient, close the keyboard from PadLink.
- **The iPhone is not listed or the connection drops** — Check the Nearby devices permission and Bluetooth pairing. If you switched screens, reopen PadLink and tap **Connect now** or **Select iPhone**. Other virtual keyboard apps or an external keyboard can conflict.

</details>

<details>
<summary><b>Build from source</b></summary>

You need JDK 17, Android SDK Platform 35, Build Tools 35.0.0 and zip. Run in Linux or a Bash environment.

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

An APK signed with your own key cannot be installed over the official release. Signing keys are not included in the repository.

- Package: `com.ukbuild.padlink` · version 3.1.0 (versionCode 51)
- APK: [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</details>
