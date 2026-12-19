<div align="center">

# PadLink

**오포패드에서 버튼을 눌러 아이폰 핫스팟을 켜고 끄세요.**

![Version](https://img.shields.io/badge/PadLink-v0.8-0F766E?style=flat-square)
![Android](https://img.shields.io/badge/Android-14%2B-206040?style=flat-square&logo=android&logoColor=white)
![Bluetooth HID](https://img.shields.io/badge/Bluetooth-HID-1756B5?style=flat-square&logo=bluetooth&logoColor=white)
![Status](https://img.shields.io/badge/Status-Experimental-92500C?style=flat-square)

[![APK 다운로드](https://img.shields.io/badge/Android_APK-다운로드-087F72?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.8/PadLink-0.8.apk)

[처음 설정하기](#setup) · [단축키](#keys) · [문제 해결](#help) · [직접 빌드](#build)

</div>

PadLink는 안드로이드 태블릿을 **블루투스 키보드**로 사용합니다. 태블릿에서 단축키를 보내면 아이폰의 ‘전체 키보드 접근’이 해당 키에 등록된 단축어를 실행합니다. 소리 신호, 인터넷 중계 서버, 루팅, 탈옥이 필요하지 않습니다.

> [!IMPORTANT]
> 최초 한 번은 아이폰에서 단축어를 만들고 키를 등록해야 합니다. PadLink가 전송한 키를 아이폰이 실행했는지는 앱에서 확인할 수 없습니다. 잠금 상태에서 실행되거나 Wi-Fi가 자동 연결된다는 보장은 없습니다.

| 탭 | 주요 기능 |
| --- | --- |
| 핫스팟 | 아이폰 선택 및 켜기·끄기 단축키 전송 |
| 사용법 | 아이폰 단축어 설정과 키 등록 안내 |
| 업데이트 | 새 버전 확인 및 설치, 개발자 프로필과 프로젝트 소개 |
| 설정 | 다크 모드 · 글꼴 · 연결 확인 |

| 핫스팟 | 연결 확인 · 라이트 | 설정 · 다크 |
| --- | --- | --- |
| ![핫스팟](docs/home.jpg) | ![연결 확인](docs/connection.jpg) | ![다크 모드](docs/dark.jpg) |

하단 아이콘은 왼쪽부터 **핫스팟 · 사용법 · 업데이트 · 설정** 순서입니다. 아이콘을 누르거나 좌우로 밀어 이동하세요. 길게 누르면 메뉴 이름이 보이고, 새 버전이 있으면 업데이트 아이콘에 빨간 점이 표시됩니다. 업데이트 탭에서 [WaraGe 프로필](https://github.com/WaraGe)과 [프로젝트 소개](https://github.com/WaraGe/Iphone_Android_Nonstophotspot#readme)를 열 수 있습니다.

**설정 → 다크 모드**에서 기본값인 자동을 선택하면 시스템 테마를 따릅니다. 켜기와 끄기는 시스템과 독립적으로 동작하며 다음 실행에도 유지됩니다.
 
**설정 → 글꼴**에서 32 MB 이하의 TTF 또는 OTF 파일을 선택하고 미리보기를 확인한 뒤 적용합니다. 글꼴은 앱 안에만 저장됩니다. 시스템 기본으로 복원할 수 있습니다. 파일 선택 시 앱을 벗어나면 키보드를 다시 연결해야 할 수 있습니다.

새 버전을 찾으면 팝업에서 **지금 업데이트** 또는 **나중에**를 선택하세요. 같은 버전의 팝업은 앱 프로세스가 유지되는 동안 한 번만 표시됩니다.

**처음 한 번** 핫스팟 탭에서 아이폰을 선택하세요. 키보드 연결에 성공하면 그 기기의 블루투스 주소와 이름을 앱 안에 저장합니다. v0.7에서 업데이트한 경우에도 처음 한 번은 선택해야 합니다.

- 메인이나 위젯에서 **켜기·끄기**를 누르면 기억한 기기에 연결한 뒤 요청한 단축키를 한 번 전송합니다. 앱을 열기만 하면 단축키를 보내지 않습니다.
- **바로 연결**은 단축키를 보내지 않고 키보드만 연결합니다. 저장된 아이폰이 페어링 목록에 없으면 다시 선택합니다.
- **설정 → 연결 확인 → 기기 변경**에서 새 기기를 선택하세요. **기억 지우기**는 앱의 기기 기록을 지우고 키보드 연결을 종료합니다. 시스템 페어링과 Wi-Fi 등록은 유지됩니다.

연결한 뒤 **설정 → 연결 확인**에서 ‘단축키 전송 준비 완료’를 확인하세요. O+ Connect의 알림 연결과 PadLink의 블루투스 키보드 연결은 별개입니다. 앱 내 탭을 이동해도 키보드 세션은 유지됩니다.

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
2. 태블릿에 [PadLink-0.8.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.8/PadLink-0.8.apk)를 설치합니다. [릴리즈 페이지](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v0.8)에서도 받을 수 있습니다.
3. PadLink에서 **아이폰 선택**을 누르고 주변 기기 권한을 허용합니다. 필요하면 시작 버튼을 다시 누릅니다.
4. 목록에서 아이폰을 선택하고 **키보드 연결됨**이 표시될 때까지 앱을 열어 둡니다.

<a id="keys"></a>

### 3. 아이폰에 단축키 등록하기

아이폰 **설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근**을 켭니다. **명령 → 단축어**에서 저장한 단축어를 선택합니다. 키 입력을 기다리는 화면에서 아래의 PadLink 버튼을 누르고 아이폰에서 완료를 선택합니다.

| PadLink 버튼 | 전송하는 키 | 등록할 단축어 |
| --- | --- | --- |
| 핫스팟 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 핫스팟 켬 |
| 핫스팟 끔 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 핫스팟 끔 |

기존에 F8을 사용했다면 아이폰에서 ‘핫스팟 켬’ 명령만 Ctrl + Shift + 1로 다시 등록하세요. 이미 1과 2를 쓰고 있다면 그대로 사용할 수 있습니다.

### 4. 평소 사용하기

**설정 → 다크 모드 → 빠른 실행**에서 제어센터 타일 또는 홈 위젯 추가를 요청합니다. 추가 창이 뜨지 않으면 제어센터 편집이나 홈 화면 위젯 목록에서 PadLink를 찾으세요. 위젯 제목을 누르면 앱이 열립니다. 켜기·끄기를 누르면 앱이 열리고 필요할 때 아이폰을 선택합니다. 30초 안에 키보드가 연결되면 요청한 단축키를 한 번 전송합니다.

**설정 → 연결 확인 → Wi-Fi 선택**에서 아이폰 핫스팟에 연결한 다음 **현재 Wi-Fi 등록**을 누르고 이름을 확인합니다. Android에서 Wi-Fi 이름을 확인하려면 정확한 위치 권한과 위치 기능이 필요합니다. 비밀번호는 저장하지 않습니다. 등록을 마치면 메인에서도 Wi-Fi 선택을 열 수 있습니다.

앱을 열어 둔 상태에서 등록한 Wi-Fi 이름과 일치하고 IPv4 주소를 받으면 PadLink 키보드만 종료합니다. 같은 이름의 다른 네트워크와 구분할 수 없으므로 고유한 이름을 사용하세요. 이미 핫스팟에 연결된 상태에서 키보드를 다시 연결하면 끄기 단축키를 보낼 수 있습니다. 백그라운드로 전환하면 기존처럼 키보드 세션이 종료될 수 있습니다.

태블릿 빠른 설정에 **PadLink** 타일을 추가하면 앱을 바로 열 수 있습니다. 키보드를 연결하고 등록한 켬 버튼을 누른 뒤, 태블릿 Wi-Fi 목록에서 아이폰을 선택하세요. 처음 연결할 때는 아이폰의 핫스팟 암호가 필요합니다. 사용을 마치면 **핫스팟 끔 → 키보드 종료** 순서로 누르세요.

## 인앱 업데이트

v0.2에서 처음 업그레이드할 때는 다운로드 폴더의 최신 APK를 열거나 위 다운로드 버튼을 이용하세요. 같은 서명으로 기존 설치를 업데이트합니다.

**v0.3부터** 앱을 열 때 [버전 정보](update.json)를 확인합니다. 자동 확인은 업데이트 탭에서 끌 수 있습니다. 인터넷이 없어도 블루투스 버튼을 사용할 수 있습니다.

1. 새 버전 배너 또는 **업데이트 → 업데이트 설치**를 누르세요. 앱 내부에서 다운로드 진행률을 표시합니다.
2. SHA-256, 패키지명, 버전과 기존 앱 서명이 일치하는지 검사합니다. 파일은 앱 전용 캐시에 저장됩니다.
3. 처음이라면 시스템 설정에서 PadLink의 ‘이 출처 허용’을 켜고 돌아와 설치를 승인하세요. 취소했다면 **설치 계속하기**로 재시도할 수 있습니다.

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

주변 기기 권한과 블루투스 페어링을 확인하세요. PadLink를 다른 화면으로 전환하면 키보드 등록이 해제될 수 있습니다. 다시 열고 바로 연결 또는 아이폰 선택을 누르세요. 다른 가상 키보드 앱과 동시 사용하거나 패드에 외장 키보드를 연결해 쓰는 경우 충돌할 수 있습니다.

</details>

<a id="build"></a>

## 직접 빌드

JDK 17, Android SDK Platform 35, Build Tools 35.0.0 및 zip을 준비하고 ANDROID_HOME을 지정합니다. Linux 또는 Bash 환경에서 실행하세요.

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

소스에서 직접 서명한 버전과 공식 릴리즈의 서명이 다르면 서로 덮어 설치할 수 없습니다. 배포용 개인 키는 저장소에 포함하지 않습니다.

### 릴리즈 관리

- AndroidManifest.xml 버전 이름과 코드를 올리고 앱 화면의 버전 표기를 갱신합니다.
- 기존 인증서로 서명한 파일을 GitHub 정식 릴리즈에 올립니다. 예를 들어 태그가 v0.8라면 파일명은 PadLink-0.8.apk입니다.
- 릴리즈 파일을 확인한 다음 main의 update.json을 한 줄 JSON으로 갱신하세요. versionCode는 이전보다 큰 정수, version은 v를 제외한 문자열, sha256은 최종 APK의 소문자 해시입니다.

### 배포 파일 확인

| 항목 | 값 |
| --- | --- |
| 패키지 | `com.ukbuild.padlink` |
| APK | [PadLink-0.8.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v0.8/PadLink-0.8.apk) |
| SHA-256 | `d60d25465a8f729cc77fd4d241b04546b6e32d158692fe33405486db99a7d80e` |

### 참고 문서

[Apple 전체 키보드 접근](https://support.apple.com/ko-kr/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
