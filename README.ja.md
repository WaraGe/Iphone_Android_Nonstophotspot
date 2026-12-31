<div align="center">

<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 3.1.0

[APK をダウンロード · v3.1.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)

</div>

> **1.x を削除する前に設定画面を保存してください。** 署名鍵が変わったため、旧版を一度削除して 3.1.0 をインストールします。削除するとアプリデータが消えます。iPhone のショートカットはそのまま使えます。Android の権限、端末、Wi-Fi を再設定してください。

<div align="center">

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="ホットスポットをオン QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="ホットスポットをオフ QR"></a></p>
<p align="center"><sub>ホットスポットをオン　　·　　ホットスポットをオフ<br>iPhone のカメラで QR コードを読み取ってください。</sub></p>

</div>

Lab から移行する場合は設定のスケジュール画面で JSON をエクスポートし、自動化とキーボード接続を停止します。正式版で復元し、端末と Wi-Fi を選び直して動作確認後に Lab を削除してください。

<a id="changes"></a>

## PadLink 3.1.0 · アプリの更新

<div align="left">

2.x・3.0.0 正式版、Glass・Mono・Mono 2 試用版から上書きできます。更新タブで確認し、Android でインストールを承認してください。1.x は署名が異なるため、削除前に設定を控えてください。

- 背景を白と黒に統一し、下部バーや設定メニューをドラッグで切り替えられるようにしました。ウィジェットの配色は維持されます。
- タブレットのシステムボタンとの重なりを修正しました。アニメーションを無効にするとタブも即時に切り替わります。設定変更後もスクロール位置を保持します。
- バー、ウィジェット、カードの設定をバックアップに追加しました。古いバックアップにない新項目は現在の値を維持します。
- [iPhone の応答](docs/phone.md)の検証を強化し、ネットワーク変更時に古い値を消去します。実験機能には専用ショートカット、テザリング接続、前面の PadLink が必要です。

</div>

<img src="docs/v310/home.jpg" width="31%" alt="PadLink 3.1 · home"> <img src="docs/v310/settings.jpg" width="31%" alt="PadLink 3.1 · settings"> <img src="docs/v310/automation.jpg" width="31%" alt="PadLink 3.1 · automation">

[PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · `com.ukbuild.padlink` · 51 · [JSON](update-v2.json)

SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

<details>
<summary>以前のバージョン</summary>

### [PadLink 3.0.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.0.0)

2.x 正式版から上書き更新できます。自宅・勤務先の Wi-Fi や車の Bluetooth、曜日、休止時間を設定し、自動化の条件を確認できます。

iPhone の切り替え、月間 CSV、速度グラフ、横画面の2列表示、OLED 黒、ウィジェット設定、暗号化バックアップを追加しました。パスワードは保管してください。通信量は登録 Wi-Fi で観測した端末全体の推定値で、VPN と長い計測の中断を除きます。[iPhone からの応答](docs/phone.md)は実験機能です。専用ショートカット、接続中のテザリング、前面の PadLink が必要です。

## 1.6.0 · 最近使ったアプリから PadLink を隠す

**設定 → 動作 · 自動化 → 最近使ったアプリから PadLink を隠す**

タスクの整理中に誤って PadLink を閉じるのを防げます。**初期設定はオフ**です。オフに戻すとカードが再表示されます。アプリアイコンは残ります。

追加の権限は不要です。非表示にしてもバックグラウンドでの動作は保証されません。非対応の端末ではメッセージが表示され、スイッチがオフに戻ります。

<img src="docs/160/ja.jpg" width="320" alt="最近使ったアプリから PadLink を隠す">

[リリースノート](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.6.0)

<details>
<summary>過去の変更履歴</summary>

## 1.5.0 · 画面オフ時も Bluetooth 接続を維持

**設定 → 動作 · 自動化 → スマートロック接続を維持**

先に iPhone を選択します。画面を消すと仮想キーボードが頻繁に切断される場合のみオンにしてください。**初期設定はオフ**です。

20秒ごとに空のキーボード信号を送り、切断時は3秒、10秒、30秒の間隔で再接続を試みます。iPhone のロックは解除されません。

| 表示 · テーマ | 動作 · 自動化 |
| :---: | :---: |
| ![表示 · テーマ](docs/150/ja-display.jpg) | ![動作 · 自動化](docs/150/ja-auto.jpg) |

iPhone の切り替えや切断時にキーボードが二重登録される問題を修正しました。更新後に自動化の監視と自動オフタイマーが復元されます。

[リリースノート](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.5.0)

[PadLink 1.4.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.4.0)

### PadLink 1.3.x

<div align="left">

- **設定 → 自動化**で充電開始時、画面点灯時、再起動後にホットスポットのオンを要求できます。先に iPhone とホットスポットの Wi-Fi を登録してください。Wi-Fi 切断時の復旧も選べます。
- 通知からオフや再度オンの操作ができます。0.8 秒後のショートカット再送と、オンの送信から 30 分・1 時間・2 時間後のオフを設定できます。

</div>

<div align="left">

- Android 9 以降に対応しました。Bluetooth HID デバイスモードに対応した端末が必要です。
- ホットスポット画面から最大 300 秒間、端末の検出を許可できます。接続診断で HID の対応状況、バッテリー最適化、通知権限を確認できます。

</div>

### PadLink 1.2.0

| リキッドグラス | クラシック |
| :---: | :---: |
| ![リキッドグラス](docs/liquid.jpg) | ![クラシック](docs/classic.jpg) |

<div align="left">

- 設定の「クイック操作」でリキッドグラスとクラシックを選べます。従来の3種類はクラシックで使えます。

</div>

<details>
<summary>PadLink 1.1.0</summary>

<div align="left">

- システムの言語を自動判別します。韓国語、英語、簡体字中国語、日本語、ロシア語に対応し、その他は英語になります。設定のダークモードで言語と触覚フィードバックを変更できます。

</div>

</details>

</details>

</details>

## 主な機能

Android 9 以降の端末を仮想 Bluetooth キーボードとして使用し、iPhone にショートカットキーを送信します。クイック設定タイル、ホーム画面ウィジェット、アプリ内更新に対応します。

| ホーム | ウィジェット |
| :---: | :---: |
| ![ホーム](docs/150/home.jpg) | ![ウィジェット](docs/widget.jpg) |

<a id="setup"></a>

## 初期設定

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<div align="left">

1. iPhone に上記のオン・オフ両方のショートカットを追加します。
2. iPhone の設定 → アクセシビリティ → キーボードと入力 → フルキーボードアクセスを有効にします。
3. Android と iPhone を Bluetooth でペアリングし、PadLink で iPhone を選択します。
4. フルキーボードアクセスのコマンドでオンに Ctrl + Shift + 1、オフに Ctrl + Shift + 2 を割り当てます。
5. iPhone のロックを解除してテストし、Android の Wi-Fi 設定でホットスポットに接続します。

</div>

PadLink はキー送信を確認できますが、iPhone が実際にショートカットを実行したかは確認できません。自動接続は保証されません。

## ビルドと詳細

JDK 17、Android SDK 35、Build Tools 35.0.0 を使用し、`bash build.sh` を実行します。既存アプリの更新には同じ署名鍵が必要です。

[詳細な英語ガイド](README.en.md) · [リリース](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) · [問題報告](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/issues)

SHA-256 · `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</div>
