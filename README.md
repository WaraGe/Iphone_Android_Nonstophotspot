<div align="center">

# PadLink

**오포패드에서 버튼을 눌러 아이폰 핫스팟을 켜고 끄세요.**

![Version](https://img.shields.io/badge/PadLink-v0.2-0F766E?style=flat-square)
![Android](https://img.shields.io/badge/Android-14%2B-206040?style=flat-square&logo=android&logoColor=white)
![Bluetooth HID](https://img.shields.io/badge/Bluetooth-HID-1756B5?style=flat-square&logo=bluetooth&logoColor=white)
![Status](https://img.shields.io/badge/Status-Experimental-92500C?style=flat-square)

[![APK 다운로드](https://img.shields.io/badge/Android_APK-다운로드-087F72?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.2/PadLink-0.2.apk)

[처음 설정하기](#setup) · [단축키](#keys) · [문제 해결](#help) · [직접 빌드](#build)

</div>

PadLink는 안드로이드 태블릿을 **블루투스 키보드**로 사용합니다. 태블릿에서 단축키를 보내면 아이폰의 ‘전체 키보드 접근’이 해당 키에 등록된 단축어를 실행합니다. 소리 신호, 인터넷 중계 서버, 루팅, 탈옥이 필요하지 않습니다.

> [!IMPORTANT]
> 최초 한 번은 아이폰에서 단축어를 만들고 키를 등록해야 합니다. PadLink가 전송한 키를 아이폰이 실행했는지는 앱에서 확인할 수 없습니다. 잠금 상태에서 실행되거나 Wi-Fi가 자동 연결된다는 보장은 없습니다.

<a id="setup"></a>

## 처음 설정하기

| 준비물 | 확인할 내용 |
| --- | --- |
| 태블릿 | Android 14 이상, 블루투스 HID 장치 모드 지원 |
| 아이폰 | 개인용 핫스팟을 지원하는 요금제, 단축어 앱, 전체 키보드 접근 |
| 개발 대상 | OPPO Pad Mini와 iPhone 16 Pro 조합. 다른 모델은 호환성 확인 필요 |

### 1. 아이폰에서 단축어 두 개 만들기

1. **단축어 → +** 에서 ‘개인용 핫스팟 설정’을 검색합니다.
2. 동작을 **켬**으로 지정하고 이름을 ‘핫스팟 켬’으로 저장합니다.
3. 같은 방법으로 **끔**을 지정한 ‘핫스팟 끔’을 만듭니다.
4. 두 단축어를 직접 실행해 아이폰 설정에서 ‘다른 사람의 연결 허용’이 바뀌는지 확인합니다.

### 2. 패드를 키보드로 연결하기

1. 두 기기를 블루투스로 페어링합니다. 이미 페어링했다면 기존 연결을 유지하세요.
2. 태블릿에 [PadLink-0.2.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.2/PadLink-0.2.apk)를 설치합니다. [릴리즈 페이지](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v0.2)에서도 받을 수 있습니다.
3. PadLink에서 **블루투스 키보드 시작 · 기기 새로고침**을 누르고 주변 기기 권한을 허용합니다. 필요하면 시작 버튼을 다시 누릅니다.
4. 목록에서 아이폰을 선택하고 **HID 연결됨**이 표시될 때까지 앱을 열어 둡니다.

<a id="keys"></a>

### 3. 아이폰에 단축키 등록하기

아이폰 **설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근**을 켭니다. **명령 → 단축어**에서 저장한 단축어를 선택합니다. 키 입력을 기다리는 화면에서 아래의 PadLink 버튼을 누르고 아이폰에서 완료를 선택합니다.

| PadLink 버튼 | 전송하는 키 | 등록할 단축어 |
| --- | --- | --- |
| 핫스팟 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 핫스팟 켬 |
| 핫스팟 끔 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 핫스팟 끔 |

기존에 F8을 사용했다면 아이폰에서 ‘핫스팟 켬’ 명령만 Ctrl + Shift + 1로 다시 등록하세요. 이미 1과 2를 쓰고 있다면 그대로 사용할 수 있습니다.

### 4. 평소 사용하기

태블릿 빠른 설정에 **PadLink 키보드** 타일을 추가하면 앱을 바로 열 수 있습니다. 키보드를 연결하고 등록한 켬 버튼을 누른 뒤, 태블릿 Wi-Fi 목록에서 아이폰을 선택하세요. 처음 연결할 때는 아이폰의 핫스팟 암호가 필요합니다. 사용을 마치면 **핫스팟 끔 → 키보드 종료** 순서로 누르세요.

## 자동 업데이트

v0.2는 처음 한 번 직접 설치하세요. 이후 앱을 새로 열면 GitHub의 [버전 정보](update.json)를 조회합니다. 새 버전이 있으면 Android 다운로드 관리자에 해당 릴리즈 APK를 버전별로 한 번 요청합니다. 모바일 데이터가 사용될 수 있습니다.

다운로드 알림 또는 다운로드 폴더에서 파일을 열어 설치를 승인하세요. 다운로드가 실패했다면 앱의 **GitHub에서 최신 버전 받기**를 사용하세요. 인터넷이 없어도 블루투스 버튼은 사용할 수 있습니다.

<a id="help"></a>

## 문제 해결

<details>
<summary><strong>키는 등록되는데 핫스팟이 바뀌지 않아요.</strong></summary>

아이폰 잠금을 풀고 홈 화면에서 시험하세요. 전체 키보드 접근 스위치가 켜져 있는지, 켬 버튼이 등록한 조합과 같은지 확인하세요. 단축어 앱에서 직접 실행해도 실패하면 먼저 아이폰의 핫스팟 설정을 확인하세요.

</details>

<details>
<summary><strong>아이폰에 파란 테두리가 표시되거나 화면 키보드가 사라져요.</strong></summary>

파란 테두리는 전체 키보드 접근의 초점 표시입니다. 모양 설정에서 자동 가리기 시간을 줄여 보세요. 입력이 불편하면 PadLink에서 키보드 종료를 누르세요.

</details>

<details>
<summary><strong>패드에서 아이폰이 보이지 않거나 연결이 끊겨요.</strong></summary>

주변 기기 권한과 블루투스 페어링을 확인하세요. PadLink를 다른 화면으로 전환하면 키보드 등록이 해제될 수 있습니다. 다시 열고 키보드 시작을 누르세요. 다른 가상 키보드 앱과 동시 사용하거나 패드에 외장 키보드를 연결해 쓰는 경우 충돌할 수 있습니다.

</details>

<a id="build"></a>

## 직접 빌드

Python 3.10 이상을 권장합니다. 저장소 루트에서 아래 명령을 실행하세요.

```bash
python -m pip install -r requirements.txt
python build.py
python verify.py
```

- `build.py`가 AndroidManifest.xml과 DEX를 생성하고 APK에 서명합니다. Android SDK는 필요하지 않습니다.
- `verify.py`는 서명, DEX 구조, 단축키 전송 순서를 검사합니다. 실제 기기 연결은 별도 테스트가 필요합니다.
- 최초 빌드 시 로컬 서명 키 `private.pem`이 생성됩니다. 키는 안전한 곳에 백업하고 GitHub에 올리지 마세요. 다른 키로 서명한 APK는 배포본 위에 설치할 수 없습니다.

### 배포 파일 확인

| 항목 | 값 |
| --- | --- |
| 패키지 | `com.ukbuild.padlink` |
| APK | [PadLink-0.2.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.2/PadLink-0.2.apk) |
| SHA-256 | `e9f3eab5f92b1fe798e4c391ac233c5ce08b822b4594b8be16ceca4724e3f072` |

### 참고 문서

[Apple 전체 키보드 접근](https://support.apple.com/ko-kr/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
