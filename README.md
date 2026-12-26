<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink Lab 2.0.0

[**PadLink Lab 2.0.0 · APK ↓**](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) · [설정과 사용법](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/blob/lab/README.md#setup) · [GitHub Release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)

Android 9+ · `com.ukbuild.padlinklab` · 37

<img src="docs/lab200/ko-home.jpg" width="29%" alt="PadLink Lab · home"> <img src="docs/lab200/ko-smart.jpg" width="29%" alt="PadLink Lab · smart"> <img src="docs/lab200/ko-schedule.jpg" width="29%" alt="PadLink Lab · schedule">

</div>

**이전 Lab 2.0.0을 설치했다면** 이 파일을 한 번 덮어 설치하세요. 빌드 37부터 앱을 열 때 Lab 업데이트를 자동으로 확인합니다. 새 버전이 나오면 알림에서 업데이트를 누르고 Android 설치 화면에서 승인하세요. 자동 확인은 업데이트 탭에서 끌 수 있습니다.

정식 PadLink 1.6.0과 별도로 설치됩니다. 정식판을 삭제할 필요는 없습니다. 두 앱이 동시에 키보드 연결을 시도하지 않도록 먼저 기존 앱에서 자동화와 연결 유지를 끄고 키보드를 종료하세요. Lab에서 아이폰과 핫스팟 Wi-Fi를 다시 선택하세요.

- 연결 상태에 따라 첫 화면에서 다음 동작을 안내합니다. 위젯에는 연결 시간과 기기 전체의 예상 통신량을 표시할 수 있습니다.
- **설정 → 동작 · 자동화 → 스마트**에서 집·회사 Wi-Fi, 화면 꺼짐 후 종료, 자동 켜기 차단, 일시정지 시간을 설정하세요. **예약·연동**에서 요일별 켜기·끄기, JSON 설정 백업, Tasker·MacroDroid를 설정합니다.
- 키보드 종료 뒤 재연결되는 문제와 연결 대기 중 멈추는 문제를 수정했습니다. 잠금 중 자동 끄기 요청은 알림에서 다시 실행할 수 있습니다.

[Update](docs/lab200/update.jpg) · SHA-256 `5dc8fb71fa24ece2a4a65b9d116cec8d01ab351842e5e96725ea419e1bebfd3c`

<a id="setup"></a>

## 처음 설정하기

| 준비물 | 확인할 내용 |
| --- | --- |
| 스마트폰 또는 태블릿 | Android 9 이상, 블루투스 HID 장치 모드 지원 |
| 아이폰 | 개인용 핫스팟을 지원하는 요금제, 단축어 앱, 전체 키보드 접근 |
| 사용자 작동 확인 | OPPO Pad Mini + iPhone 16 Pro. 다른 기기는 제조사와 펌웨어에 따라 HID 지원 여부가 달라질 수 있습니다. |

### 1. 아이폰에 단축어 추가

아이폰에서 아래 두 링크를 열어 단축어를 각각 추가하세요. 안드로이드 기기에서는 **사용법 → 켬 QR 코드 / 끔 QR 코드**를 아이폰 카메라로 스캔하세요. 이미 등록했다면 이 단계는 건너뛰세요. 단축키 등록은 [3단계](#keys)에서 따로 진행합니다.

[![핫스팟 켜기](docs/shortcut-ko-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![핫스팟 끄기](docs/shortcut-ko-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<details>
<summary>직접 만들기</summary>

1. **단축어 → +** 에서 ‘개인용 핫스팟 설정’을 검색합니다.
2. 동작을 **켬**으로 지정하고 이름을 ‘개인용 핫스팟 켬’으로 저장합니다.
3. 같은 방법으로 **끔**을 지정한 ‘개인용 핫스팟 끔’을 만듭니다.
4. 두 단축어를 직접 실행해 아이폰 설정에서 ‘다른 사람의 연결 허용’이 바뀌는지 확인합니다.

</details>

### 2. 안드로이드 기기를 가상 키보드로 연결하기

1. 두 기기를 블루투스로 페어링합니다. 이미 페어링했다면 기존 연결을 유지하세요.
2. 안드로이드 기기에 [PadLink-Lab-2.0.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk)를 설치합니다. [릴리즈 페이지](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)에서도 받을 수 있습니다.
3. PadLink에서 **아이폰 선택**을 누르고 주변 기기 권한을 허용합니다. 필요하면 아이폰 선택을 다시 누릅니다.
4. 목록에서 아이폰을 선택하고 **가상 키보드 연결됨**이 표시될 때까지 앱을 열어 둡니다.

<a id="keys"></a>

### 3. 아이폰에 단축키 등록하기

아이폰 **설정 → 손쉬운 사용 → 키보드 및 입력 → 전체 키보드 접근**을 켭니다. **명령 → 단축어**에서 저장한 단축어를 선택합니다. 키 입력을 기다리는 화면에서 아래의 PadLink 버튼을 누르고 아이폰에서 완료를 선택합니다.

| PadLink 버튼 | 전송하는 키 | 등록할 단축어 |
| --- | --- | --- |
| 핫스팟 켜기 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>1</kbd> | 개인용 핫스팟 켬 |
| 핫스팟 끔 | <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>2</kbd> | 개인용 핫스팟 끔 |

기존에 F8을 사용했다면 아이폰에서 ‘개인용 핫스팟 켬’ 명령만 Ctrl + Shift + 1로 다시 등록하세요. 이미 1과 2를 쓰고 있다면 그대로 사용할 수 있습니다.

### 4. 평소 사용하기

**설정 → 빠른 실행**에서 제어센터 타일과 홈 화면 위젯을 추가할 수 있습니다. 추가 창이 뜨지 않으면 제어센터 편집이나 홈 화면 위젯 목록에서 PadLink를 찾으세요.

### 위젯과 제어센터에서 바로 제어하기

처음 한 번은 앱에서 아이폰을 선택해 블루투스 키보드 연결을 완료하세요. 그다음부터는 앱 화면을 열지 않고 사용할 수 있습니다.

- **홈 위젯**에서 켜기 또는 끄기를 직접 누르세요. 기존 위젯이 계속 앱을 열면 위젯을 삭제한 뒤 다시 추가하세요.
- **제어센터 타일**은 처음엔 켜기를 요청합니다. 이후 마지막으로 전송에 성공한 명령의 반대 동작을 요청합니다. 아이폰에서 직접 상태를 바꾼 경우 위젯에서 원하는 동작을 지정하세요.
- **활성 표시**는 명령 처리 중이거나 등록한 Wi-Fi 연결을 기다린다는 뜻입니다. 아이폰에서 핫스팟이 실제로 켜졌는지는 확인할 수 없습니다.
- **Wi-Fi 대기**는 켜기 전송 후 최대 90초입니다. 등록된 Wi-Fi에 연결되면 두 곳의 강조 표시가 해제됩니다. 대기 중 위젯의 끄기나 타일을 누르면 끄기를 요청할 수 있습니다.
- **실행 조건**은 주변 기기 권한과 블루투스입니다. 등록한 Wi-Fi 확인에는 정확한 위치 권한과 위치 기능이 필요합니다. Wi-Fi를 등록하지 않았거나 위치 확인이 제한되면 전송 결과만 표시합니다. 기기에 따라 백그라운드 키보드 등록이 제한될 수 있습니다.

### 핫스팟 연결 시 키보드 자동 종료

**핫스팟 → 핫스팟 연결 시 키보드 자동 종료 → Wi-Fi 선택**에서 아이폰 핫스팟에 연결한 다음 **현재 Wi-Fi 등록**을 누르고 이름을 확인합니다. Android에서 Wi-Fi 이름을 확인하려면 정확한 위치 권한과 위치 기능이 필요합니다. 비밀번호는 저장하지 않습니다. 등록 후에는 네트워크 이름 옆 스위치로 자동 종료를 켜거나 끌 수 있습니다.

앱을 열어 둔 상태에서 등록한 Wi-Fi 이름과 일치하고 IPv4 주소를 받으면 PadLink 키보드만 종료합니다. 같은 이름의 다른 네트워크와 구분할 수 없으므로 고유한 이름을 사용하세요. 이미 핫스팟에 연결된 상태에서 키보드를 다시 연결하면 끄기 단축키를 보낼 수 있습니다. 백그라운드로 전환하면 기존처럼 키보드 세션이 종료될 수 있습니다.

안드로이드 기기의 Wi-Fi 목록에서 아이폰을 선택하세요. 처음 연결할 때는 아이폰의 핫스팟 암호가 필요합니다. 빠른 실행 서비스는 요청이 끝나면 키보드 등록을 해제합니다.
