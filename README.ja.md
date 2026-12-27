<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 2.1.0

[APK をダウンロード · v2.1.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk)

</div>

> **1.x を削除する前に設定画面を保存してください。** 署名鍵が変わったため、旧版を一度削除して 2.1.0 をインストールします。削除するとアプリデータが消えます。iPhone のショートカットはそのまま使えます。Android の権限、端末、Wi-Fi を再設定してください。

<div align="center">

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="ホットスポットをオン QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="ホットスポットをオフ QR"></a></p>
<p align="center"><sub>ホットスポットをオン　　·　　ホットスポットをオフ<br>iPhone のカメラで QR コードを読み取ってください。</sub></p>

</div>

Lab から移行する場合は設定のスケジュール画面で JSON をエクスポートし、自動化とキーボード接続を停止します。正式版で復元し、端末と Wi-Fi を選び直して動作確認後に Lab を削除してください。

<a id="changes"></a>

## PadLink 2.1.0 · アプリの更新

2.0.x から上書き更新できます。スマート設定で自宅・職場・外出・車を手動選択し、充電、残量20%以下、Bluetooth、アプリの条件を設定します。使用状況へのアクセス許可後、端末内で判定し、このルールでオンにした場合のみ離れて約30秒後にWi-Fiを確認しオフを要求します。速度、7日間の推定通信量、通知を追加。下部バー、ウィジェット背景、接続復旧、匿名診断、コード再発行に対応。更新とバックアップ検証も改善しました。

2.0 以降は起動時に更新を確認します。更新をタップし、Android でインストールを承認してください。自動確認は更新画面でオフにできます。

- 接続状況に応じて次の操作を案内します。ウィジェットに接続時間と端末全体の推定通信量を表示できます。
- **設定 → 動作 · 自動化 → スマート**で Wi-Fi、画面オフ後の終了、一時停止を設定します。**予約・連携**で曜日予約、JSON バックアップ、Tasker/MacroDroid 連携を設定します。
- キーボード停止後の再接続と接続待ちの問題を修正しました。ロック中の自動オフは通知から再試行できます。

<img src="docs/v210/home.jpg" width="23%" alt="PadLink · home"> <img src="docs/v210/rules.jpg" width="23%" alt="PadLink · rules"> <img src="docs/v210/widget.jpg" width="23%" alt="PadLink · widget"> <img src="docs/v210/update.jpg" width="23%" alt="PadLink · update">

[PadLink-2.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v2.1.0/PadLink-2.1.0.apk) · `com.ukbuild.padlink` · 40 · [JSON](update-v2.json)

SHA-256 `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948`

<details>
<summary>以前のバージョン</summary>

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

## PadLink 1.3.1

- **設定 → 自動化**で充電開始時、画面点灯時、再起動後にホットスポットのオンを要求できます。先に iPhone とホットスポットの Wi-Fi を登録してください。Wi-Fi 切断時の復旧も選べます。
- 通知からオフや再度オンの操作ができます。0.8 秒後のショートカット再送と、オンの送信から 30 分・1 時間・2 時間後のオフを設定できます。
- 接続診断に直近 5 件の履歴を表示します。初期設定で有効なのは通知ボタンのみです。省電力設定により実行が遅れる場合があります。

## PadLink 1.3.0

- Android 9 以降に対応しました。Bluetooth HID デバイスモードに対応した端末が必要です。
- ホットスポット画面から最大 300 秒間、端末の検出を許可できます。接続診断で HID の対応状況、バッテリー最適化、通知権限を確認できます。
- 設定で**自動再接続**を有効にすると、アプリの使用中に接続が切れた場合、前回の iPhone に最大 3 回再接続を試みます。初期設定はオフで、手動で切断した場合は再試行しません。

### PadLink 1.2.0

| リキッドグラス | クラシック |
| :---: | :---: |
| ![リキッドグラス](docs/liquid.jpg) | ![クラシック](docs/classic.jpg) |

- 設定の「クイック操作」でリキッドグラスとクラシックを選べます。従来の3種類はクラシックで使えます。
- 自動・小・中・大に対応。ホーム画面でウィジェットを長押しして枠を広げると、大きく表示できます。
- 設定でデザインとボタンの不透明度を確認できます。上部でアプリを開き、オンとオフでキーを直接送信します。

<details>
<summary>PadLink 1.1.0</summary>


- システムの言語を自動判別します。韓国語、英語、簡体字中国語、日本語、ロシア語に対応し、その他は英語になります。設定のダークモードで言語と触覚フィードバックを変更できます。
- 設定を4つのタブに整理し、フォントとアイコンを「テーマ」にまとめました。
- 「クイック操作」で透明ウィジェットのスタイル3種とボタンの不透明度を選べます。オンとオフは直接送信し、↗ でアプリを開きます。
- 接続画面で直近5件の結果と時刻を確認、削除できます。診断情報のコピーに端末アドレスや Wi-Fi 名は含まれません。
- 更新画面で変更履歴を確認できます。上のボタンまたは QR コードから両方のショートカットを追加できます。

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

1. iPhone に上記のオン・オフ両方のショートカットを追加します。
2. iPhone の設定 → アクセシビリティ → キーボードと入力 → フルキーボードアクセスを有効にします。
3. Android と iPhone を Bluetooth でペアリングし、PadLink で iPhone を選択します。
4. フルキーボードアクセスのコマンドでオンに Ctrl + Shift + 1、オフに Ctrl + Shift + 2 を割り当てます。
5. iPhone のロックを解除してテストし、Android の Wi-Fi 設定でホットスポットに接続します。

PadLink はキー送信を確認できますが、iPhone が実際にショートカットを実行したかは確認できません。自動接続は保証されません。

## ビルドと詳細

JDK 17、Android SDK 35、Build Tools 35.0.0 を使用し、`bash build.sh` を実行します。既存アプリの更新には同じ署名鍵が必要です。

[詳細な英語ガイド](README.en.md) · [リリース](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) · [問題報告](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/issues)


SHA-256 · `f1548dc8f0aa378288d09e5276e2433ee44a22e393a1957125b0363a19df7948`
