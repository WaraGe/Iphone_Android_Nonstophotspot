<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink Lab 2.0.0

[**PadLink Lab 2.0.0 · APK ↓**](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) · [設定と使い方](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/blob/lab/README.ja.md#setup) · [GitHub Release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)

Android 9+ · `com.ukbuild.padlinklab` · 37

<img src="docs/lab200/home.jpg" width="29%" alt="PadLink Lab · home"> <img src="docs/lab200/smart.jpg" width="29%" alt="PadLink Lab · smart"> <img src="docs/lab200/schedule.jpg" width="29%" alt="PadLink Lab · schedule">

</div>

**旧 Lab 2.0.0 をお使いの場合**は一度だけ手動で上書きしてください。ビルド 37 から起動時に Lab の更新を確認します。更新をタップし Android で承認します。更新タブで自動確認を解除できます。

通常版 1.6.0 と併用できます。通常版の自動化と接続維持を停止し、キーボードを切断してから Lab で iPhone と Wi-Fi を選び直してください。

- 接続状況に応じて次の操作を案内します。ウィジェットに接続時間と端末全体の推定通信量を表示できます。
- **設定 → 動作 · 自動化 → スマート**で Wi-Fi、画面オフ後の終了、一時停止を設定します。**予約・連携**で曜日予約、JSON バックアップ、Tasker/MacroDroid 連携を設定します。
- キーボード停止後の再接続と接続待ちの問題を修正しました。ロック中の自動オフは通知から再試行できます。

[Update](docs/lab200/update.jpg) · SHA-256 `5dc8fb71fa24ece2a4a65b9d116cec8d01ab351842e5e96725ea419e1bebfd3c`

<a id="setup"></a>

## 初期設定

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

1. iPhone に上記のオン・オフ両方のショートカットを追加します。
2. iPhone の設定 → アクセシビリティ → キーボードと入力 → フルキーボードアクセスを有効にします。
3. Android と iPhone を Bluetooth でペアリングし、PadLink で iPhone を選択します。
4. フルキーボードアクセスのコマンドでオンに Ctrl + Shift + 1、オフに Ctrl + Shift + 2 を割り当てます。
5. iPhone のロックを解除してテストし、Android の Wi-Fi 設定でホットスポットに接続します。

PadLink はキー送信を確認できますが、iPhone が実際にショートカットを実行したかは確認できません。自動接続は保証されません。
