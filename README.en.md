<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink Lab 2.0.0

[**PadLink Lab 2.0.0 · APK ↓**](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) · [Setup and usage](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/blob/lab/README.en.md#setup) · [GitHub Release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)

Android 9+ · `com.ukbuild.padlinklab` · 37

<img src="docs/lab200/home.jpg" width="29%" alt="PadLink Lab · home"> <img src="docs/lab200/smart.jpg" width="29%" alt="PadLink Lab · smart"> <img src="docs/lab200/schedule.jpg" width="29%" alt="PadLink Lab · schedule">

</div>

**Already on Lab 2.0.0?** Install this APK over the previous Lab build once. Starting with build 37, Lab checks for updates on launch. Tap Update and approve installation in Android. You can turn off automatic checks in Update.

Lab installs alongside PadLink 1.6.0. Keep the original app installed, disable its automations and keep-alive, and disconnect its keyboard before selecting your iPhone and Wi-Fi again in Lab.

- The dashboard suggests a next step. The widget can show connection duration and an estimate of device-wide traffic.
- Use **Settings → Behavior · Automation → Smart** for saved networks, screen-off timers, pauses and auto-on limits. **Schedules & apps** includes weekly schedules, JSON settings backups and Tasker/MacroDroid integration.
- Fixes unwanted reconnection after stopping the keyboard and stalled connection attempts. Retry a locked auto-off request from the notification.

[Update](docs/lab200/update.jpg) · SHA-256 `5dc8fb71fa24ece2a4a65b9d116cec8d01ab351842e5e96725ea419e1bebfd3c`

<a id="setup"></a>

## First-time setup

| Item | Requirements |
| --- | --- |
| Android phone or tablet | Android 9 or later with Bluetooth HID device mode |
| iPhone | A plan that supports Personal Hotspot, the Shortcuts app and Full Keyboard Access |
| User-tested pairing | OPPO Pad Mini and iPhone 16 Pro. HID support may vary by model and firmware. |

### 1. Add the iPhone shortcuts

Open both links on your iPhone or scan the QR codes under **Guide (사용법)** with the iPhone camera. Skip this step if the shortcuts are installed. Assign the keys separately in [step 3](#keys).

[![Enable hotspot](docs/shortcut-en-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Disable hotspot](docs/shortcut-en-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<details>
<summary>Create manually</summary>

1. In **Shortcuts**, tap **+** and search for **Set Personal Hotspot**.
2. Set the action to **On** and name it **Hotspot On**.
3. Repeat with **Off** and name it **Hotspot Off**.
4. Run each shortcut manually. Check that **Allow Others to Join** changes in your iPhone’s Personal Hotspot settings.

</details>

### 2. Connect your Android device as a keyboard

1. Pair the devices over Bluetooth. If they are already paired, keep that pairing.
2. Install [PadLink-Lab-2.0.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) on your Android device. The APK is also on the [release page](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0).
3. In PadLink, tap **Select iPhone (아이폰 선택)** and grant the Nearby devices permission. Tap again if needed.
4. Choose your iPhone and keep PadLink open until **가상 키보드 연결됨** (Keyboard connected) appears.

<a id="keys"></a>

### 3. Assign keyboard shortcuts on your iPhone

Open **Settings → Accessibility → Keyboards & Typing → Full Keyboard Access** and turn it on. Go to **Commands → Shortcuts** and select the shortcut you created. While the iPhone waits for key input, press the corresponding PadLink button and tap **Done** on the iPhone.

| PadLink button | Keys sent | iPhone shortcut |
| --- | --- | --- |
| On · 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | Hotspot On · 개인용 핫스팟 켬 |
| Off · 끄기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | Hotspot Off · 개인용 핫스팟 끔 |

If you used F8, reassign only Hotspot On to Ctrl + Shift + 1. Existing assignments for 1 and 2 still work.

### 4. Use the widget and Quick Settings tile

In **Settings → Quick access (빠른 실행)**, add the widget and Quick Settings tile. If no prompt appears, look for PadLink in the launcher’s widget picker or the Control Center editor.

After connecting the iPhone as a keyboard host once, you can send commands without opening PadLink.

- **Widget** — Tap On or Off. If an older widget still opens PadLink, remove it and add it again.
- **Quick Settings tile** — The first tap requests On. Later taps alternate based on the last command sent successfully. If you changed the hotspot directly on the iPhone, use the widget to send a specific command.
- **Highlighted controls** indicate that PadLink is sending a command or waiting for Wi-Fi. They do not confirm the iPhone’s hotspot state.
- **Wi-Fi wait** lasts up to 90 seconds after sending On. Both highlights clear when the Android device joins the saved network. Tap Off or the tile to request Off while waiting.
- **Permissions** — Turn on Bluetooth and grant Nearby devices access. To check Wi-Fi, enable Location and grant precise location access. Without a saved network or access to its name, PadLink can only report the send result. Some devices restrict background keyboard registration.

### Save the hotspot network and disconnect the keyboard automatically

Go to **Hotspot → Keyboard auto-disconnect → Choose Wi-Fi (Wi-Fi 선택)**. Join your iPhone’s hotspot, entering its password on the first connection. Tap **Save current Wi-Fi (현재 Wi-Fi 등록)** and confirm the name. PadLink does not store the password. Use the switch next to the saved network to turn automatic disconnect on or off.

With automatic disconnect enabled, the app ends its keyboard session when the network name matches and the Android device has an IPv4 address. Choose a unique name because networks with the same name cannot be distinguished. If already connected to the hotspot, reconnect the keyboard to send Off. Leaving the app can end a manual keyboard session. Quick access releases its keyboard registration when the request finishes.
