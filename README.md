<div align="center">

**한국어** | [English](docs/README.en.md) | [简体中文](docs/README.zh-CN.md) | [繁體中文](docs/README.zh-TW.md) | [日本語](docs/README.ja.md) | [ไทย](docs/README.th.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

**안드로이드 기기를 가상 블루투스 키보드로 연결해, 아이폰 단축어로 개인용 핫스팟을 켜고 끄는 앱입니다.**

Android 9+ · v3.1.0

[![APK 다운로드](https://img.shields.io/badge/APK_%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C-3.1.0-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)　[![최신 릴리스](https://img.shields.io/github/v/release/WaraGe/Iphone_Android_Nonstophotspot?style=for-the-badge&label=Latest&color=087B76)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/latest)

</div>

## 주요 기능

- **핫스팟 켜기·끄기** — 메인 화면, 홈 위젯, 빠른 설정 타일에서 아이폰의 핫스팟 단축어를 실행합니다.
- **자동화** — 등록한 Wi-Fi·블루투스·요일·시간 조건에 따라 자동으로 켜고 끕니다.
- **핫스팟 연결 시 키보드 자동 종료** — 등록한 핫스팟 Wi-Fi에 연결되면 가상 키보드 연결을 끊습니다.
- **사용량 확인** — 월별 사용량, CSV 내보내기, 연결 시간·속도 그래프를 제공합니다.
- **꾸미기와 백업** — 흰색/검정 테마, 아이콘·글꼴, 위젯 모양, 설정 백업을 지원합니다.
- **인앱 업데이트** — 업데이트 탭에서 새 버전을 확인하고 바로 설치합니다.

## 지원 환경

| 항목 | 내용 |
| --- | --- |
| 안드로이드 기기 | Android 9 이상, 블루투스 가상 키보드(HID)를 지원하는 스마트폰·태블릿 |
| 아이폰 | 개인용 핫스팟을 지원하는 요금제, 단축어 앱, 전체 키보드 접근 |
| 연결 | 두 기기를 블루투스로 페어링 |

<a id="setup"></a>

## 설치 및 사용법

1. **아이폰에 단축어 추가** — 아래 링크를 열어 [핫스팟 켜기](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)와 [핫스팟 끄기](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5) 단축어를 각각 추가합니다.
2. **블루투스 연결과 설치** — 두 기기를 블루투스로 페어링한 뒤 안드로이드 기기에 [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)를 설치합니다. PadLink에서 **아이폰 선택**을 눌러 아이폰을 고르고 **가상 키보드 연결됨**이 표시될 때까지 기다립니다.
3. **아이폰에 단축키 등록** — 아이폰 **설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근**을 켜고 **명령 → 단축어**에서 단축어를 고른 뒤, 키 입력 대기 화면에서 PadLink의 버튼을 누릅니다.

   | PadLink 버튼 | 전송 키 | 등록할 단축어 |
   | --- | --- | --- |
   | 핫스팟 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 개인용 핫스팟 켬 |
   | 핫스팟 끄기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 개인용 핫스팟 끔 |

4. **사용하기** — 메인 화면·홈 위젯·빠른 설정 타일에서 **켜기/끄기**를 누르고, 핫스팟이 켜지면 안드로이드의 Wi-Fi 목록에서 아이폰을 선택합니다.

## 변경 이력

[GitHub Releases](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) — 버전별 변경 사항과 이전 APK

<details>
<summary><b>권한 안내</b></summary>

| 권한 | 용도 |
| --- | --- |
| 주변 기기(블루투스) | 아이폰을 가상 키보드로 연결 |
| 위치 | Wi-Fi 이름 확인(핫스팟 연결 시 자동 종료, Wi-Fi 자동화) |
| 알림 | 포그라운드 연결 유지와 상태 표시 |
| 인터넷 | 업데이트 확인과 APK 다운로드 |

</details>

<details>
<summary><b>자세한 설정과 주의사항</b></summary>

- **단축어 직접 만들기** — 아이폰 **단축어** 앱에서 ‘개인용 핫스팟 설정’ 동작을 **켬**으로 지정해 ‘개인용 핫스팟 켬’을, **끔**으로 지정해 ‘개인용 핫스팟 끔’을 저장합니다.
- **위젯·빠른 설정 타일** — 빠른 설정 타일은 처음에 켜기를 요청하고, 이후 마지막으로 성공한 명령의 반대 동작을 요청합니다. 아이폰에서 직접 상태를 바꿨다면 위젯에서 원하는 동작을 누르세요.
- **자동화** — **설정 → 동작 · 자동화 → 스마트**에서 집·회사 Wi-Fi와 차량 블루투스, 요일, 조용한 시간을 지정합니다.
- **핫스팟 연결 시 키보드 자동 종료** — **핫스팟 → 핫스팟 연결 시 키보드 자동 종료 → Wi-Fi 선택**에서 아이폰 핫스팟에 연결한 뒤 **현재 Wi-Fi 등록**을 누릅니다. 등록한 Wi-Fi 이름과 일치하고 IPv4 주소를 받으면 가상 키보드 연결만 끊습니다. 비밀번호는 저장하지 않습니다.
- **화면이 꺼져도 연결 유지** — 화면을 끌 때 연결이 자주 끊기면 **설정 → 동작 · 자동화 → 스마트 잠금 연결 유지**를 켭니다(기본값 꺼짐).
- **인앱 업데이트** — 업데이트 탭에서 새 버전을 확인하고 설치합니다. 처음에는 시스템 설정에서 ‘이 출처 허용’을 켜야 합니다.
- 아이폰이 전송된 키를 실행했는지는 앱에서 확인할 수 없습니다. 잠금 상태에서 실행되거나 Wi-Fi가 자동으로 연결되지는 않습니다.
- **1.x에서 올라오는 경우** — 서명이 달라 앱을 삭제해야 하므로 **설정 → 동작 · 자동화 → 설정 백업 → 내보내기**로 먼저 설정을 백업하세요. 삭제하면 앱 데이터가 사라집니다.

</details>

<details>
<summary><b>문제 해결</b></summary>

- **키는 등록되는데 핫스팟이 바뀌지 않아요** — 아이폰 잠금을 풀고 홈 화면에서 시험하세요. 전체 키보드 접근이 켜져 있는지, 단축어 앱에서 직접 실행했을 때 동작하는지 확인하세요.
- **아이폰에 파란 테두리가 보이거나 화면 키보드가 사라져요** — 파란 테두리는 전체 키보드 접근의 초점 표시입니다. 입력이 불편하면 PadLink에서 키보드 종료를 누르세요.
- **아이폰이 보이지 않거나 연결이 끊겨요** — 주변 기기 권한과 블루투스 페어링을 확인하세요. 다른 화면으로 전환했다면 다시 PadLink를 열어 **바로 연결** 또는 **아이폰 선택**을 누르세요. 다른 가상 키보드 앱이나 외장 키보드와 충돌할 수 있습니다.

</details>

<details>
<summary><b>개발 · 직접 빌드</b></summary>

JDK 17, Android SDK Platform 35, Build Tools 35.0.0과 zip이 필요합니다. Linux 또는 Bash 환경에서 실행하세요.

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

소스에서 직접 서명한 APK는 공식 릴리즈와 서명이 달라 덮어 설치할 수 없습니다. 개인 키는 저장소에 포함하지 않습니다.

- 패키지: `com.ukbuild.padlink` · 버전 3.1.0 (versionCode 51)
- APK: [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

</details>
