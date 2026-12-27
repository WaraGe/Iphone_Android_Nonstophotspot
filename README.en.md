<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 2.1.0

**Control your iPhone hotspot from your Android phone or tablet.**

Android 9+　·　[2.1.0 · Stable release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v2.1.0)

[![Download APK](https://img.shields.io/badge/Download_APK-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk)

</div>

> **Before removing 1.x, take screenshots of your settings.** The signing key changed. Uninstall PadLink once, then install 2.1.0. Uninstalling clears app data. Keep your iPhone shortcuts and set up Android permissions, device and Wi-Fi again.

<div align="center">

[![Enable hotspot](docs/shortcut-en-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Disable hotspot](docs/shortcut-en-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="Enable hotspot QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="Disable hotspot QR"></a></p>
<p align="center"><sub>Enable hotspot　　·　　Disable hotspot<br>Scan the QR codes with your iPhone camera.</sub></p>

[Setup](#setup) · [Keyboard shortcuts](#keys) · [Troubleshooting](#help) · [What’s new](#changes) · [Build](#build)

</div>

From Lab, export settings as JSON in Settings → Behavior · Automation → Schedules & apps. Stop automation and the keyboard. Restore in PadLink, reselect your device and Wi-Fi, and verify before removing Lab.

<a id="changes"></a>

## PadLink 2.1.0 · App updates

Upgrade over 2.0.x. In Settings → Behavior · Automation → Smart, manually select Home, Work, Away or Car. Set charging and low battery (≤20%) rules, Bluetooth devices and apps. Optional usage access detects app changes locally while unlocked. Only sessions started by the rule request off about 30 seconds after exit on the registered Wi-Fi.

Daily alerts, speeds and seven-day totals estimate device traffic during monitored intervals on the saved default Wi-Fi. VPN, sleep and system restrictions may cause gaps. Customize the bottom bar and widget background. Added connection repair, redacted diagnostics, token masking and rotation, backup checks, fresh manual update checks and download progress.

Starting with 2.0, PadLink checks on launch. Tap Update and approve installation in Android. Automatic checks can be disabled in Update.

- The dashboard suggests a next step. The widget can show connection duration and an estimate of device-wide traffic.
- Use **Settings → Behavior · Automation → Smart** for saved networks, screen-off timers, pauses and auto-on limits. **Schedules & apps** includes weekly schedules, JSON settings backups and Tasker/MacroDroid integration.
- Fixes unwanted reconnection after stopping the keyboard and stalled connection attempts. Retry a locked auto-off request from the notification.

<img src="docs/v210/home.jpg" width="23%" alt="PadLink · home"> <img src="docs/v210/rules.jpg" width="23%" alt="PadLink · rules"> <img src="docs/v210/widget.jpg" width="23%" alt="PadLink · widget"> <img src="docs/v210/update.jpg" width="23%" alt="PadLink · update">

[PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) · `com.ukbuild.padlink` · 40 · [JSON](update-v2.json)

SHA-256 `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948`

<details>
<summary>Previous releases</summary>

## 1.6.0 · Hide PadLink from recent apps

**Settings → Behavior · Automation → Hide PadLink from recent apps**

Turn this on to avoid swiping PadLink away when clearing recent apps. It is **off by default**. Turn it off to restore the card. The launcher icon stays in place.

No new permissions are required. Hiding the card does not guarantee background operation. On unsupported devices, PadLink shows a message and turns the switch back off.

<img src="docs/160/en.jpg" width="320" alt="Hide PadLink from recent apps">

[Release notes](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.6.0)

<details>
<summary>Previous releases</summary>

## 1.5.0 · Keep the Bluetooth link active with the screen off

**Settings → Behavior · Automation → Keep Smart Lock link**

Select your iPhone first. Enable this only if the virtual keyboard disconnects when the screen turns off. It is **off by default**. Leave it off if the connection is stable.

PadLink sends an empty keyboard report every 20 seconds and retries after 3, 10 and 30 seconds if disconnected. This does not unlock the iPhone.

| Display · Theme | Behavior · Automation |
| :---: | :---: |
| ![Display · Theme](docs/150/en-display.jpg) | ![Behavior · Automation](docs/150/en-auto.jpg) |

Switching iPhones or disconnecting no longer registers the keyboard twice. App updates restore monitoring and pending auto-off timers.

[Release notes](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.5.0)

[PadLink 1.4.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.4.0)

## PadLink 1.3.1

- Under **Settings → Automation**, optionally request hotspot activation when charging begins, the screen wakes or the device reboots. Save your iPhone and hotspot Wi-Fi first. Recovery can request activation again after a Wi-Fi drop.
- Turn off or restart the hotspot from a notification. Optionally repeat the shortcut after 0.8 seconds or schedule an off request 30 minutes, 1 hour or 2 hours after sending the on command.
- Connection diagnostics shows the five latest actions. Only notification buttons are enabled by default. Battery restrictions may delay automation.

## PadLink 1.3.0

- Install on Android 9 or later. Your device must support Bluetooth HID device mode.
- Make your device discoverable for up to 300 seconds from Hotspot. Check HID availability, battery optimization and notification permissions in connection diagnostics.
- Enable **Auto-reconnect** in Settings to retry the last iPhone up to three times after an unexpected disconnect while the app is open. It is off by default and skips manual disconnects.

### PadLink 1.2.0

| Liquid Glass | Classic |
| :---: | :---: |
| ![Liquid Glass](docs/liquid.jpg) | ![Classic](docs/classic.jpg) |

- Switch between Liquid Glass and Classic in **Settings → Quick access**. Classic includes the original Glass, Minimal and Solid styles.
- Choose Auto, Small, Medium or Large. If space is limited, long-press the widget on your home screen and expand its frame.
- Preview the design and button opacity in settings. Tap the header to open PadLink or use On and Off to send commands directly.

<details>
<summary>PadLink 1.1.0</summary>


- PadLink follows your system language and supports Korean, English, Simplified Chinese, Japanese and Russian. Other languages default to English. Select a language or enable haptics under **Settings → Dark mode**.
- The four settings tabs are Display · Theme / Behavior · Automation / Connection / Quick access. Find fonts and icons together under **Theme**.
- In **Quick access**, choose Glass, Minimal or Solid and adjust button opacity. The transparent widget sends On and Off directly. Tap ↗ to open PadLink.
- **Connection** shows up to five recent results with timestamps. Clear the log or copy diagnostics without device addresses or Wi-Fi names.
- Read release notes in the Update tab. The buttons and QR codes above link to the two iPhone shortcuts.

</details>

</details>

</details>

PadLink connects your Android phone or tablet as a **virtual Bluetooth keyboard**. The Android device sends a key combination and Full Keyboard Access on your iPhone runs the assigned shortcut. Select the hotspot in the Android device’s Wi-Fi settings to get online.

| Home | Widget |
| :---: | :---: |
| ![Home](docs/150/home.jpg) | ![Widget](docs/widget.jpg) |

> [!IMPORTANT]
> Add both shortcuts and assign their keys on your iPhone first. PadLink can report that it sent the keys, but it cannot confirm that iOS ran the shortcut. Unlocking the iPhone or joining its Wi-Fi network manually may be necessary.

<details>
<summary>Features and settings</summary>

### Find your way around

The app interface and screenshots are in Korean. The four icons along the bottom appear in this order.

| Tab | What you can do |
| --- | --- |
| Hotspot · 핫스팟 | Select an iPhone and send the On or Off command |
| Guide · 사용법 | Set up iPhone shortcuts and assign keys |
| Updates · 업데이트 | Check for and install updates, view the developer profile and project page |
| Settings · 설정 | Dark mode, Theme, Connection and Quick access |

Tap an icon or swipe across the bar to switch tabs. Press and hold an icon to see its label. A red dot on Updates means a new version is available. The tab also links to [WaraGe](https://github.com/WaraGe) and the [project overview](README.en.md).

**Settings → Display · Theme → Icon (아이콘)** lets you change the home screen icon. A check mark identifies the current choice. Pick **Aurora Link (오로라 링크)** to restore the default.

**Settings → Display · Theme (화면 · 테마)** defaults to Auto (자동), which follows the system theme. On (켜기) and Off (끄기) override the system setting and persist across launches.

**Settings → Display · Theme → Font (글꼴)** lets you preview and apply a TTF or OTF file up to 32 MB. The font stays in PadLink. You can restore the system font at any time. You may need to reconnect the keyboard after leaving the app to select a file.

When an update appears, choose **Update (업데이트)** or **Later (나중에)**. PadLink shows the prompt once per version while the app process is running.

### Remember an iPhone

Select the iPhone on the Hotspot tab once. After the first successful keyboard connection, PadLink saves the device’s Bluetooth address and name locally.

- **On / Off** in the app or widget reconnects to the saved iPhone and sends the requested combination once. Opening PadLink alone sends no keys.
- **Connect now (바로 연결)** connects the keyboard without sending a command. Select the phone again if it is missing from the paired devices list.
- **Settings → Connection status (연결 확인) → Change device (기기 변경)** lets you choose another phone. **Forget (기억 지우기)** clears the saved phone and ends the keyboard session. Bluetooth pairing and the saved Wi-Fi network remain intact.

Look for **단축키 전송 준비 완료** (Ready to send) under Connection status. The keyboard connection is independent of O+ Connect notifications. Switching between PadLink tabs keeps the session open.

</details>

<a id="setup"></a>

## First-time setup

| Item | Requirements |
| --- | --- |
| Android phone or tablet | Android 9 or later with Bluetooth HID device mode |
| iPhone | A plan that supports Personal Hotspot, the Shortcuts app and Full Keyboard Access |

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
2. Install [PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) on your Android device. The APK is also on the [release page](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v2.1.0).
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

## In-app updates

Since v2.0, PadLink checks [version information](update-v2.json) on launch. Disable automatic checks on the Updates tab if preferred. Bluetooth commands work offline.

1. Tap the new version banner or **Updates → Install update (업데이트 설치)**. You can follow download progress in the app.
2. PadLink checks the SHA-256 digest, package name, version and signing certificate. It keeps the APK in its private cache.
3. On the first install, enable **Allow from this source** for PadLink in Android settings, then return and approve installation. If you cancel, tap **Continue installation (설치 계속하기)** to retry.

<details>
<summary>1.0.0 · Stable release</summary>

- Home now identifies the virtual Bluetooth keyboard. The guide includes QR codes and sharing links for both iPhone shortcuts.
- Save Wi-Fi and manage automatic keyboard disconnection below the hotspot controls. Existing settings carry over.
- Add the tile and widget from **Settings → Quick access**. The widget now has a transparent background with translucent buttons.

<details>
<summary>Earlier changes</summary>

- Light mode pairs the sky blue and mint of Aurora Link with white cards and navy text.
- Connection status and iPhone selection now sit at the top. Tap the mint **On** tile or the peach **Off** tile. Bluetooth settings and keyboard disconnect are below them.
- Dark mode uses the same layout. Your keyboard shortcuts stay the same.

- **Icons** — Aurora Link is the new default in v1.0 Beta. All ten previous icons, including Blue Wave, are still available. The launcher may take a moment to refresh.
- **Dialogs** — Rounded cards and pill buttons follow the app theme and font. The update prompt compares the installed and available versions.
- **Hotspot commands** — Ctrl + Shift + 1 and 2 replace the separate F8 and O+ Connect buttons.
- **Reconnection** — PadLink remembers the last successfully connected iPhone. Change or forget it without removing Bluetooth pairing.
- **Automatic disconnect** — End the keyboard session when the Android device joins the saved hotspot network.
- **Diagnostics** — Check permissions, Bluetooth, pairing, the selected phone and keyboard registration. Improved timeout messages and background key transmission keep the interface responsive.
- **Quick access** — Send commands from the widget or tile and track the wait for Wi-Fi on both.
- **Navigation** — A floating bar with blur and refraction supports taps, swipes and long-press labels. The main screen has fewer headings and duplicate buttons.
- **Appearance** — Choose light, dark or system mode. Preview custom fonts and restore the default.
- **Help** — Follow the in-app setup guide or open the developer profile and project page.
- **Updates** — A red dot and a dialog announce updates. PadLink verifies the APK before opening Android’s installer. Automatic checks are optional.

</details>

</details>

<a id="help"></a>

## Troubleshooting

<details>
<summary><strong>The keys register, but the hotspot does not change.</strong></summary>

Unlock the iPhone and try from its Home Screen. Check that Full Keyboard Access is on and the assigned key matches the button. If running the shortcut manually fails too, check Personal Hotspot settings first.

</details>

<details>
<summary><strong>A blue outline appears or the iPhone keyboard disappears.</strong></summary>

The outline indicates Full Keyboard Access focus. Shorten the auto-hide delay under Appearance. Tap **Disconnect keyboard (키보드 종료)** in PadLink to use the onscreen keyboard again.

</details>

<details>
<summary><strong>The Android device cannot find the iPhone or keeps disconnecting.</strong></summary>

Check Nearby devices permission and Bluetooth pairing. If switching apps ended the session, return to PadLink and tap Connect now or Select iPhone. Other virtual keyboard apps or a physical keyboard connected to the Android device may interfere.

</details>

<a id="build"></a>

## Build from source

Install JDK 17, Android SDK Platform 35, Build Tools 35.0.0 and zip. Set ANDROID_HOME and run these commands in Bash.

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

An APK signed with a different key cannot replace the official build in place. The repository excludes the private signing key.

### Publishing a release

- Increment the version name and code in AndroidManifest.xml and update the version shown in the app.
- Sign the APK with the existing key. Publish PadLink-2.1.0.apk under v2.1.0, with [release notes](.github/RELEASE_TEMPLATE.md) in Korean, English, Simplified Chinese, Japanese and Russian.
- Verify the published file before updating update-v2.json on main. Use a one-line JSON object with an increasing integer versionCode, a version string without v and the lowercase sha256 of the final APK.

### Verify the download

| Field | Value |
| --- | --- |
| Package | `com.ukbuild.padlink` |
| APK | [PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) |
| SHA-256 | `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948` |

### References

[Apple Full Keyboard Access](https://support.apple.com/en-us/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
