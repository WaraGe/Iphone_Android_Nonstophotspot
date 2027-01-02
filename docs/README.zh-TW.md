<div align="center">

[한국어](../README.md) | [English](README.en.md) | [简体中文](README.zh-CN.md) | **繁體中文** | [日本語](README.ja.md) | [ไทย](README.th.md)

<img src="../res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

**在 Android 裝置上以虛擬藍牙鍵盤執行 iPhone 捷徑，開關個人熱點。**

Android 9+ · v3.1.0

[![下載 APK](https://img.shields.io/badge/%E4%B8%8B%E8%BC%89_APK-3.1.0-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)　[![最新版本](https://img.shields.io/github/v/release/WaraGe/Iphone_Android_Nonstophotspot?style=for-the-badge&label=Latest&color=087B76)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/latest)

</div>

## 主要功能

- **開關熱點** — 在主畫面、桌面小工具或快速設定磚執行 iPhone 熱點捷徑。
- **自動化** — 依已儲存的 Wi-Fi、藍牙、星期與安靜時段條件自動開關。
- **連上熱點後自動中斷鍵盤** — 連線到已登記的熱點 Wi-Fi 後中斷虛擬鍵盤連線。
- **用量統計** — 每月用量、CSV 匯出、連線時間與速度圖表。
- **外觀與備份** — 白色/黑色主題、圖示與字型、小工具樣式與設定備份。
- **應用程式內更新** — 在更新頁面檢查並安裝新版本。

## 支援環境

| 項目 | 說明 |
| --- | --- |
| Android 裝置 | Android 9 以上，支援藍牙虛擬鍵盤(HID)的手機或平板 |
| iPhone | 支援個人熱點的方案、捷徑 App、完整鍵盤取用 |
| 連線 | 兩台裝置以藍牙配對 |

<a id="setup"></a>

## 安裝與使用

1. **在 iPhone 加入捷徑** — 開啟下方連結，分別加入[開啟熱點](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)與[關閉熱點](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)捷徑。
2. **藍牙配對與安裝** — 兩台裝置以藍牙配對後，在 Android 裝置安裝 [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)。在 PadLink 點**選擇 iPhone**，選取你的 iPhone，等待顯示**虛擬鍵盤已連線**。
3. **在 iPhone 註冊按鍵** — 在 iPhone 開啟**設定 → 輔助使用 → 鍵盤與輸入 → 完整鍵盤取用**，於**指令 → 捷徑**選擇捷徑，然後在等待按鍵的畫面按下 PadLink 的按鈕。

   | PadLink 按鈕 | 傳送按鍵 | 要註冊的捷徑 |
   | --- | --- | --- |
   | 開啟熱點 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 個人熱點開 |
   | 關閉熱點 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 個人熱點關 |

4. **日常使用** — 在主畫面、桌面小工具或快速設定磚按下**開/關**，熱點開啟後在 Android 的 Wi-Fi 清單中選擇 iPhone。

## 更新紀錄

[GitHub Releases](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) — 各版本變更與舊版 APK

<details>
<summary><b>權限說明</b></summary>

| 權限 | 用途 |
| --- | --- |
| 附近裝置(藍牙) | 將 iPhone 連線為虛擬鍵盤 |
| 位置 | 讀取 Wi-Fi 名稱(連上熱點後自動中斷、Wi-Fi 自動化) |
| 通知 | 保持前景連線並顯示狀態 |
| 網際網路 | 檢查更新並下載 APK |

</details>

<details>
<summary><b>詳細設定與注意事項</b></summary>

- **自行建立捷徑** — 在 iPhone 的**捷徑** App 加入「設定個人熱點」動作，設為**開啟**並存為「個人熱點開」，設為**關閉**並存為「個人熱點關」。
- **小工具與快速設定磚** — 磚第一次要求開啟，之後要求上一次成功指令的相反動作。若在 iPhone 上直接改變狀態，請在小工具按下想要的動作。
- **自動化** — 在**設定 → 行為 · 自動化 → 智慧**中設定住家/公司 Wi-Fi、車用藍牙、星期與安靜時段。
- **連上熱點後自動中斷鍵盤** — 在**熱點 → 連上熱點時自動中斷鍵盤 → 選擇 Wi-Fi**連上 iPhone 熱點後點**登記目前 Wi-Fi**。名稱一致並取得 IPv4 位址時，只中斷虛擬鍵盤連線。不儲存密碼。
- **螢幕關閉時保持連線** — 關閉螢幕時連線經常中斷，請開啟**設定 → 行為 · 自動化 → 保持智慧鎖連線**(預設關閉)。
- **應用程式內更新** — 在更新頁面檢查並安裝新版本。首次需在系統設定允許「安裝未知應用程式」。
- 應用程式無法確認 iPhone 是否真的執行了傳送的按鍵。鎖定狀態下執行或自動連線 Wi-Fi 皆不保證。
- **從 1.x 升級** — 簽章不同，需要解除安裝應用程式。請先用**設定 → 行為 · 自動化 → 設定備份 → 匯出**備份。解除安裝後應用程式資料會被清除。

</details>

<details>
<summary><b>疑難排解</b></summary>

- **按鍵已註冊但熱點沒有變化** — 解鎖 iPhone 並在主畫面測試。確認完整鍵盤取用已開啟，並在捷徑 App 直接執行是否正常。
- **iPhone 出現藍色框線或螢幕鍵盤消失** — 藍色框線是完整鍵盤取用的焦點提示。輸入不便時可在 PadLink 中關閉鍵盤。
- **找不到 iPhone 或連線中斷** — 檢查附近裝置權限與藍牙配對。切換過畫面時重新開啟 PadLink，點**立即連線**或**選擇 iPhone**。其他虛擬鍵盤 App 或外接鍵盤可能衝突。

</details>

<details>
<summary><b>開發 · 自行編譯</b></summary>

需要 JDK 17、Android SDK Platform 35、Build Tools 35.0.0 與 zip。請在 Linux 或 Bash 環境執行。

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

自行簽章編譯的 APK 與官方版本簽章不同，無法覆蓋安裝。倉庫不包含簽章私鑰。

- 套件：`com.ukbuild.padlink` · 版本 3.1.0 (versionCode 51)
- APK：[PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</details>
