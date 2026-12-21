<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

[APK をダウンロード · v1.1.1](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v1.1.1/PadLink-1.1.1.apk)

[![ホットスポットをオン](docs/shortcut-ja-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![ホットスポットをオフ](docs/shortcut-ja-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="ホットスポットをオン QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="ホットスポットをオフ QR"></a></p>
<p align="center"><sub>ホットスポットをオン　　·　　ホットスポットをオフ<br>iPhone のカメラで QR コードを読み取ってください。</sub></p>

</div>

Android スマートフォンやタブレットから iPhone のインターネット共有を操作できます。

<a id="changes"></a>

## PadLink 1.1.1

- 半透明のウィジェットの上部をタップするとアプリが開きます。オン・オフは直接送信できます。
- 高さに合わせてボタンを調整します。小さい場合は文字のみ、余裕があればテザリングと電源のアイコンも表示します。
- 「設定 → クイック操作」で3種類のスタイルとボタンの不透明度をプレビューできます。

[ガラス](docs/quick.jpg)　·　[ミニマル](docs/minimal.jpg)　·　[ソリッド](docs/solid.jpg)

<details>
<summary>PadLink 1.1.0</summary>


- システムの言語を自動判別します。韓国語、英語、簡体字中国語、日本語、ロシア語に対応し、その他は英語になります。設定のダークモードで言語と触覚フィードバックを変更できます。
- 設定を4つのタブに整理し、フォントとアイコンを「テーマ」にまとめました。
- 「クイック操作」で透明ウィジェットのスタイル3種とボタンの不透明度を選べます。オンとオフは直接送信し、↗ でアプリを開きます。
- 接続画面で直近5件の結果と時刻を確認、削除できます。診断情報のコピーに端末アドレスや Wi-Fi 名は含まれません。
- 更新画面で変更履歴を確認できます。上のボタンまたは QR コードから両方のショートカットを追加できます。

</details>

## 主な機能

Android 14 以降の端末を仮想 Bluetooth キーボードとして使用し、iPhone にショートカットキーを送信します。クイック設定タイル、ホーム画面ウィジェット、アプリ内更新に対応します。

| ライト | ダーク | クイック操作 | ウィジェット |
|---|---|---|---|
| ![](docs/home.jpg) | ![](docs/dark.jpg) | ![](docs/quick.jpg) | ![](docs/widget.jpg) |

[設定](docs/settings.jpg) · [テーマ](docs/theme.jpg) · [接続](docs/connection.jpg) · [更新](docs/updates.jpg)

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
