<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

[APK をダウンロード · v1.4.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v1.4.0/PadLink-1.4.0.apk)

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="ホットスポットをオン QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="ホットスポットをオフ QR"></a></p>
<p align="center"><sub>ホットスポットをオン　　·　　ホットスポットをオフ<br>iPhone のカメラで QR コードを読み取ってください。</sub></p>

</div>

Android スマートフォンやタブレットから iPhone のインターネット共有を操作できます。

<a id="changes"></a>

## 1.4.0 · 設定ガイド

![表示 · テーマ / 動作 · 自動化 / 接続確認 / クイック操作](docs/settings-140-ja.svg)

言語とフォントは「表示 · テーマ」、触覚フィードバックと自動再接続は「動作 · 自動化」で設定します。画面が狭い場合や文字が大きい場合はタブが2段になります。

スイッチのラベルにも選択したフォントが反映されます。ダークモードではオンとオフの違いが見やすくなりました。

| 表示 · テーマ | 動作 · 自動化 | ダークモード |
| :---: | :---: | :---: |
| ![表示 · テーマ](docs/140-display.jpg) | ![動作 · 自動化](docs/140-auto.jpg) | ![ダークモード](docs/140-dark.jpg) |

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

## 主な機能

Android 9 以降の端末を仮想 Bluetooth キーボードとして使用し、iPhone にショートカットキーを送信します。クイック設定タイル、ホーム画面ウィジェット、アプリ内更新に対応します。

| ホーム | ウィジェット |
| :---: | :---: |
| ![ホーム](docs/home.jpg) | ![ウィジェット](docs/widget.jpg) |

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


SHA-256 · `a4e3e97a2646ba868a924cddb26c1c547921c1bf2d1609f5006eadf035410f20`
