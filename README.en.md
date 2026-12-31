<div align="center">

<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 3.1.0

**Control your iPhone hotspot from your Android phone or tablet.**

Android 9+　·　[3.1.0 · Stable release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.1.0)

[![Download APK](https://img.shields.io/badge/Download_APK-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)

</div>

> **Before removing 1.x, take screenshots of your settings.** The signing key changed. Uninstall PadLink once, then install 3.1.0. Uninstalling clears app data. Keep your iPhone shortcuts and set up Android permissions, device and Wi-Fi again.

<div align="center">

[![Enable hotspot](docs/shortcut-en-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Disable hotspot](docs/shortcut-en-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="Enable hotspot QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="Disable hotspot QR"></a></p>
<p align="center"><sub>Enable hotspot　　·　　Disable hotspot<br>Scan the QR codes with your iPhone camera.</sub></p>

[Setup](#setup) · [Keyboard shortcuts](#keys) · [Troubleshooting](#help) · [What’s new](#changes) · [Build](#build)

</div>

From Lab, export settings as JSON in Settings → Behavior · Automation → Schedules & apps. Stop automation and the keyboard. Restore in PadLink, reselect your device and Wi-Fi, and verify before removing Lab.

<a id="changes"></a>

## PadLink 3.1.0 · App updates

<div align="left">

Update in place from official 2.x, 3.0.0 or the Glass, Mono and Mono 2 previews. Check for updates and confirm installation in Android. Users of 1.x must record their settings before uninstalling because the signing key changed.

- Swipe across the bottom bar and settings menus. Light and dark backgrounds are white and black. Widgets retain their colors.
- Tablet navigation clears the system buttons. Disabling motion now covers tab changes. Settings retain the scroll position.
- Backups include more bar, widget and card options. Older backups leave missing new preferences unchanged.
- [iPhone replies](docs/phone.md) have stricter checks and clear on network changes. This experiment requires a separate shortcut, a connected hotspot and PadLink in the foreground.

</div>

<img src="docs/v310/home.jpg" width="31%" alt="PadLink 3.1 · home"> <img src="docs/v310/settings.jpg" width="31%" alt="PadLink 3.1 · settings"> <img src="docs/v310/automation.jpg" width="31%" alt="PadLink 3.1 · automation">

[PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · `com.ukbuild.padlink` · 51 · [JSON](update-v2.json)

SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

<details>
<summary>Previous releases</summary>

### [PadLink 3.0.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.0.0)

Update directly from official 2.x builds. Under **Settings → Behavior · Automation → Smart**, assign home and work Wi-Fi or a car Bluetooth device, set days and quiet hours and test conditions. Manual-off holds survive pauses.

Switch iPhones, export monthly CSV reports and see speed history. Usage estimates cover observed device traffic on the saved Wi-Fi, excluding VPN and long gaps. Wide layouts, OLED black, widget controls and encrypted backups are available. Keep your backup password safe. [Optional iPhone replies](docs/phone.md) require a separate shortcut, a connected hotspot and PadLink in the foreground. This feature is experimental.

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

### PadLink 1.3.x

<div align="left">

- Under **Settings → Automation**, optionally request hotspot activation when charging begins, the screen wakes or the device reboots. Save your iPhone and hotspot Wi-Fi first. Recovery can request activation again after a Wi-Fi drop.
- Turn off or restart the hotspot from a notification. Optionally repeat the shortcut after 0.8 seconds or schedule an off request 30 minutes, 1 hour or 2 hours after sending the on command.

</div>

<div align="left">

- Install on Android 9 or later. Your device must support Bluetooth HID device mode.
- Make your device discoverable for up to 300 seconds from Hotspot. Check HID availability, battery optimization and notification permissions in connection diagnostics.

</div>

### PadLink 1.2.0

| Liquid Glass | Classic |
| :---: | :---: |
| ![Liquid Glass](docs/liquid.jpg) | ![Classic](docs/classic.jpg) |

<div align="left">

- Switch between Liquid Glass and Classic in **Settings → Quick access**. Classic includes the original Glass, Minimal and Solid styles.

</div>

<details>
<summary>PadLink 1.1.0</summary>

<div align="left">

- PadLink follows your system language and supports Korean, English, Simplified Chinese, Japanese and Russian. Other languages default to English. Select a language or enable haptics under **Settings → Dark mode**.

</div>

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
| Hotspot | Select an iPhone and send the On or Off command |
| Guide | Set up iPhone shortcuts and assign keys |
| Updates | Check for and install updates, view the developer profile and project page |
| Settings | Dark mode, Theme, Connection and Quick access |

Tap an icon or swipe across the bar to switch tabs. Press and hold an icon to see its label. A red dot on Updates means a new version is available. The tab also links to [WaraGe](https://github.com/WaraGe) and the [project overview](README.en.md).

**Settings → Display · Theme → Icon** lets you change the home screen icon. A check mark identifies the current choice. Pick **Aurora Link** to restore the default.

**Settings → Display · Theme** defaults to Auto, which follows the system theme. On and Off override the system setting and persist across launches.

**Settings → Display · Theme → Font** lets you preview and apply a TTF or OTF file up to 32 MB. The font stays in PadLink. You can restore the system font at any time. You may need to reconnect the keyboard after leaving the app to select a file.

When an update appears, choose **Update** or **Later**. PadLink shows the prompt once per version while the app process is running.

### Remember an iPhone

Select the iPhone on the Hotspot tab once. After the first successful keyboard connection, PadLink saves the device’s Bluetooth address and name locally.

<div align="left">

- **On / Off** in the app or widget reconnects to the saved iPhone and sends the requested combination once. Opening PadLink alone sends no keys.
- **Connect now** connects the keyboard without sending a command. Select the phone again if it is missing from the paired devices list.
- **Settings → Connection status → Change device** lets you choose another phone. **Forget** clears the saved phone and ends the keyboard session. Bluetooth pairing and the saved Wi-Fi network remain intact.

</div>

Look for **Ready to send** under Connection status. The keyboard connection is independent of O+ Connect notifications. Switching between PadLink tabs keeps the session open.

</details>

<a id="setup"></a>

## First-time setup

| Item | Requirements |
| --- | --- |
| Android phone or tablet | Android 9 or later with Bluetooth HID device mode |
| iPhone | A plan that supports Personal Hotspot, the Shortcuts app and Full Keyboard Access |

### 1. Add the iPhone shortcuts

Open both links on your iPhone or scan the QR codes under **Guide** with the iPhone camera. Skip this step if the shortcuts are installed. Assign the keys separately in [step 3](#keys).

[![Enable hotspot](docs/shortcut-en-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Disable hotspot](docs/shortcut-en-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<details>
<summary>Create manually</summary>

<div align="left">

1. In **Shortcuts**, tap **+** and search for **Set Personal Hotspot**.
2. Set the action to **On** and name it **Hotspot On**.
3. Repeat with **Off** and name it **Hotspot Off**.
4. Run each shortcut manually. Check that **Allow Others to Join** changes in your iPhone’s Personal Hotspot settings.

</div>

</details>

### 2. Connect your Android device as a keyboard

<div align="left">

1. Pair the devices over Bluetooth. If they are already paired, keep that pairing.
2. Install [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) on your Android device. The APK is also on the [release page](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.1.0).
3. In PadLink, tap **Select iPhone** and grant the Nearby devices permission. Tap again if needed.
4. Choose your iPhone and keep PadLink open until **Keyboard connected** appears.

</div>

<a id="keys"></a>

### 3. Assign keyboard shortcuts on your iPhone

Open **Settings → Accessibility → Keyboards & Typing → Full Keyboard Access** and turn it on. Go to **Commands → Shortcuts** and select the shortcut you created. While the iPhone waits for key input, press the corresponding PadLink button and tap **Done** on the iPhone.

| PadLink button | Keys sent | iPhone shortcut |
| --- | --- | --- |
| On | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | Hotspot On |
| Off | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | Hotspot Off |

If you used F8, reassign only Hotspot On to Ctrl + Shift + 1. Existing assignments for 1 and 2 still work.

### 4. Use the widget and Quick Settings tile

In **Settings → Quick access**, add the widget and Quick Settings tile. If no prompt appears, look for PadLink in the launcher’s widget picker or the Control Center editor.

After connecting the iPhone as a keyboard host once, you can send commands without opening PadLink.

<div align="left">

- **Widget** — Tap On or Off. If an older widget still opens PadLink, remove it and add it again.
- **Quick Settings tile** — The first tap requests On. Later taps alternate based on the last command sent successfully. If you changed the hotspot directly on the iPhone, use the widget to send a specific command.
- **Highlighted controls** indicate that PadLink is sending a command or waiting for Wi-Fi. They do not confirm the iPhone’s hotspot state.
- **Wi-Fi wait** lasts up to 90 seconds after sending On. Both highlights clear when the Android device joins the saved network. Tap Off or the tile to request Off while waiting.
- **Permissions** — Turn on Bluetooth and grant Nearby devices access. To check Wi-Fi, enable Location and grant precise location access. Without a saved network or access to its name, PadLink can only report the send result. Some devices restrict background keyboard registration.

</div>

### Save the hotspot network and disconnect the keyboard automatically

Go to **Hotspot → Keyboard auto-disconnect → Choose Wi-Fi**. Join your iPhone’s hotspot, entering its password on the first connection. Tap **Save current Wi-Fi** and confirm the name. PadLink does not store the password. Use the switch next to the saved network to turn automatic disconnect on or off.

With automatic disconnect enabled, the app ends its keyboard session when the network name matches and the Android device has an IPv4 address. Choose a unique name because networks with the same name cannot be distinguished. If already connected to the hotspot, reconnect the keyboard to send Off. Leaving the app can end a manual keyboard session. Quick access releases its keyboard registration when the request finishes.

## In-app updates

Since v2.0, PadLink checks [version information](update-v2.json) on launch. Disable automatic checks on the Updates tab if preferred. Bluetooth commands work offline.

<div align="left">

1. Tap the new version banner or **Updates → Install update**. You can follow download progress in the app.
2. PadLink checks the SHA-256 digest, package name, version and signing certificate. It keeps the APK in its private cache.
3. On the first install, enable **Allow from this source** for PadLink in Android settings, then return and approve installation. If you cancel, tap **Continue installation** to retry.

</div>

<a id="help"></a>

## Troubleshooting

<details>
<summary><strong>The keys register, but the hotspot does not change.</strong></summary>

Unlock the iPhone and try from its Home Screen. Check that Full Keyboard Access is on and the assigned key matches the button. If running the shortcut manually fails too, check Personal Hotspot settings first.

</details>

<details>
<summary><strong>A blue outline appears or the iPhone keyboard disappears.</strong></summary>

The outline indicates Full Keyboard Access focus. Shorten the auto-hide delay under Appearance. Tap **Disconnect keyboard** in PadLink to use the onscreen keyboard again.

</details>

<details>
<summary><strong>The Android device cannot find the iPhone or keeps disconnecting.</strong></summary>

Check Nearby devices permission and Bluetooth pairing. If switching apps ended the session, return to PadLink and tap Connect now or Select iPhone. Other virtual keyboard apps or a physical keyboard connected to the Android device may interfere.

</details>

<a id="build"></a>

## Build from source

Install JDK 17, Android SDK Platform 35, Build Tools 35.0.0 and zip. Set ANDROID_HOME and run these commands in Bash.

<div align="left">

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

</div>

An APK signed with a different key cannot replace the official build in place. The repository excludes the private signing key.

### Publishing a release

<div align="left">

- Increment the version name and code in AndroidManifest.xml and update the version shown in the app.
- Sign the APK with the existing key. Publish PadLink-3.1.0.apk under v3.1.0, with [release notes](.github/RELEASE_TEMPLATE.md) in Korean, English, Simplified Chinese, Japanese and Russian.
- Verify the published file before updating update-v2.json on main. Use a one-line JSON object with an increasing integer versionCode, a version string without v and the lowercase sha256 of the final APK.

</div>

### Verify the download

| Field | Value |
| --- | --- |
| Package | `com.ukbuild.padlink` |
| APK | [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) |
| SHA-256 | `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249` |

### References

[Apple Full Keyboard Access](https://support.apple.com/en-us/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)

</div>
