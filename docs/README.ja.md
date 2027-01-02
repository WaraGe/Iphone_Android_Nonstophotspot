<div align="center">

[한국어](../README.md) | [English](README.en.md) | [简体中文](README.zh-CN.md) | [繁體中文](README.zh-TW.md) | **日本語** | [ไทย](README.th.md)

<img src="../res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

**Android 端末を仮想 Bluetooth キーボードとして接続し、iPhone のショートカットで個人用ホットスポットをオン・オフするアプリです。**

Android 9+ · v3.1.0

[![APK をダウンロード](https://img.shields.io/badge/APK_%E3%83%80%E3%82%A6%E3%83%B3%E3%83%AD%E3%83%BC%E3%83%89-3.1.0-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)　[![最新リリース](https://img.shields.io/github/v/release/WaraGe/Iphone_Android_Nonstophotspot?style=for-the-badge&label=Latest&color=087B76)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/latest)

</div>

## 主な機能

- **ホットスポットのオン・オフ** — メイン画面、ホームウィジェット、クイック設定タイルから iPhone のホットスポットショートカットを実行します。
- **自動化** — 登録した Wi-Fi・Bluetooth・曜日・静かな時間の条件で自動的に切り替えます。
- **ホットスポット接続時にキーボードを終了** — 登録したホットスポット Wi-Fi に接続すると仮想キーボード接続を切ります。
- **使用量** — 月別使用量、CSV 書き出し、接続時間・速度グラフ。
- **見た目とバックアップ** — 白/黒テーマ、アイコン・フォント、ウィジェットのスタイル、設定バックアップ。
- **アプリ内更新** — 更新タブで新しいバージョンを確認してインストールします。

## 対応環境

| 項目 | 内容 |
| --- | --- |
| Android 端末 | Android 9 以上、Bluetooth 仮想キーボード(HID)対応のスマートフォン・タブレット |
| iPhone | 個人用ホットスポット対応の料金プラン、ショートカットアプリ、フルキーボードアクセス |
| 接続 | 2 台の端末を Bluetooth でペアリング |

<a id="setup"></a>

## インストールと使い方

1. **iPhone にショートカットを追加** — 下のリンクを開いて[ホットスポットをオン](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)と[ホットスポットをオフ](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)のショートカットをそれぞれ追加します。
2. **Bluetooth 接続とインストール** — 2 台を Bluetooth でペアリングし、Android 端末に [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) をインストールします。PadLink で **iPhone を選択**を押して iPhone を選び、**仮想キーボード接続済み**と表示されるまで待ちます。
3. **iPhone にキーを登録** — iPhone の**設定 → アクセシビリティ → キーボードと入力 → フルキーボードアクセス**をオンにし、**コマンド → ショートカット**でショートカットを選んでから、キー入力待ちの画面で PadLink のボタンを押します。

   | PadLink のボタン | 送信キー | 登録するショートカット |
   | --- | --- | --- |
   | ホットスポットをオン | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 個人用ホットスポット オン |
   | ホットスポットをオフ | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 個人用ホットスポット オフ |

4. **ふだんの使い方** — メイン画面・ホームウィジェット・クイック設定タイルで**オン/オフ**を押し、ホットスポットがオンになったら Android の Wi-Fi 一覧から iPhone を選びます。

## 更新履歴

[GitHub Releases](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) — バージョンごとの変更と過去の APK

<details>
<summary><b>権限について</b></summary>

| 権限 | 用途 |
| --- | --- |
| 付近のデバイス(Bluetooth) | iPhone を仮想キーボードとして接続 |
| 位置情報 | Wi-Fi 名を確認(ホットスポット接続時の自動終了、Wi-Fi 自動化) |
| 通知 | フォアグラウンド接続の維持と状態表示 |
| インターネット | 更新の確認と APK のダウンロード |

</details>

<details>
<summary><b>詳しい設定と注意事項</b></summary>

- **ショートカットを自分で作る** — iPhone の**ショートカット**アプリで「個人用ホットスポットを設定」アクションを**オン**にして「個人用ホットスポット オン」、**オフ**にして「個人用ホットスポット オフ」として保存します。
- **ウィジェットとクイック設定タイル** — タイルは最初にオンを要求し、以降は最後に成功したコマンドの逆の動作を要求します。iPhone で直接状態を変えた場合は、ウィジェットで望む動作を押してください。
- **自動化** — **設定 → 動作・自動化 → スマート**で自宅・職場の Wi-Fi、車の Bluetooth、曜日、静かな時間を設定します。
- **ホットスポット接続時にキーボードを終了** — **ホットスポット → ホットスポット接続時にキーボードを自動終了 → Wi-Fi を選択**で iPhone のホットスポットに接続し、**現在の Wi-Fi を登録**を押します。登録した名前と一致し IPv4 アドレスを受け取ると、仮想キーボード接続だけを終了します。パスワードは保存しません。
- **画面オフでも接続を維持** — 画面を消すと接続がよく切れる場合は、**設定 → 動作・自動化 → スマートロック接続を維持**をオンにします(既定はオフ)。
- **アプリ内更新** — 更新タブで新しいバージョンを確認してインストールします。初回はシステム設定で「この提供元を許可」をオンにする必要があります。
- 送信したキーを iPhone が実際に実行したかはアプリでは確認できません。ロック中の実行や Wi-Fi の自動接続は保証されません。
- **1.x からの更新** — 署名が異なるためアプリを削除する必要があります。先に**設定 → 動作・自動化 → 設定バックアップ → エクスポート**でバックアップしてください。削除するとアプリデータは消えます。

</details>

<details>
<summary><b>トラブルシューティング</b></summary>

- **キーは登録されるがホットスポットが変わらない** — iPhone のロックを解除してホーム画面で試してください。フルキーボードアクセスがオンか、ショートカットアプリで直接実行して動くかを確認してください。
- **iPhone に青い枠が出る、または画面キーボードが消える** — 青い枠はフルキーボードアクセスのフォーカス表示です。入力しづらいときは PadLink でキーボードを終了してください。
- **iPhone が見えない、または接続が切れる** — 付近のデバイス権限と Bluetooth ペアリングを確認してください。画面を切り替えた場合は PadLink を開き直して**すぐ接続**または **iPhone を選択**を押してください。他の仮想キーボードアプリや外付けキーボードと競合することがあります。

</details>

<details>
<summary><b>開発 · 自分でビルド</b></summary>

JDK 17、Android SDK Platform 35、Build Tools 35.0.0、zip が必要です。Linux または Bash 環境で実行してください。

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

自分で署名した APK は公式リリースと署名が異なるため上書きインストールできません。署名用の秘密鍵はリポジトリに含まれません。

- パッケージ: `com.ukbuild.padlink` · バージョン 3.1.0 (versionCode 51)
- APK: [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</details>
