<div align="center">

<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink 3.1.0

**안드로이드 기기에서 아이폰 핫스팟을 켜고 끕니다.**  
PadLink가 블루투스 키보드로 연결되어 아이폰에 등록한 단축어를 실행합니다.

Android 9+　·　[3.1.0 · 정식 출시](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.1.0)

[![APK 다운로드](https://img.shields.io/badge/APK_%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C-1766CA?style=for-the-badge&logo=android&logoColor=white)](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)

</div>

> **1.x 사용자는 삭제 전에 설정을 캡처하세요.** 서명키가 바뀌어 기존 PadLink를 한 번 삭제하고 3.1.0을 설치해야 합니다. 삭제하면 앱 데이터가 사라집니다. iPhone 단축어는 그대로 두고 Android에서 권한과 기기, Wi-Fi를 다시 설정하세요.

<div align="center">

[![핫스팟 켜기](docs/shortcut-ko-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![핫스팟 끄기](docs/shortcut-ko-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="핫스팟 켜기 QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="핫스팟 끄기 QR"></a></p>
<p align="center"><sub>핫스팟 켜기　　·　　핫스팟 끄기<br>아이폰 카메라로 QR 코드를 스캔하세요.</sub></p>

[처음 설정하기](#setup) · [단축키](#keys) · [문제 해결](#help) · [업데이트 내역](#changes) · [직접 빌드](#build)

</div>

Lab에서 옮긴다면 **설정 → 동작 · 자동화 → 예약·연동 → 설정 백업 → 내보내기**로 JSON을 저장하고 자동화와 키보드 연결을 종료하세요. 정식판에서 복원하고 기기와 Wi-Fi를 다시 선택한 뒤 정상 작동을 확인하고 Lab을 삭제하세요.

<a id="changes"></a>

## PadLink 3.1.0 · 앱 업데이트

<div align="left">

2.x·3.0.0 정식판과 Glass·Mono·Mono 2 시험판은 **앱을 삭제하지 않고** 업데이트할 수 있습니다. 업데이트 탭에서 **업데이트 확인**을 누르고 Android 설치 화면에서 승인하세요. 1.x는 서명이 달라 삭제 전 설정을 따로 기록해야 합니다.

- 화면 배경을 라이트는 흰색, 다크는 검은색으로 통일했습니다. 하단바와 설정 메뉴를 옆으로 끌어 이동할 수 있습니다. 위젯의 기존 색상은 유지됩니다.
- 태블릿에서 시스템 버튼과 하단바가 겹치는 문제를 수정했습니다. 애니메이션을 끄면 탭 전환도 즉시 끝나고, 설정 변경 후 스크롤 위치가 유지됩니다.
- 설정 백업에 하단바·위젯·카드 표시 옵션을 추가했습니다. 이전 백업에서 빠진 새 옵션은 현재 값을 유지합니다.
- 아이폰 상태 응답의 데이터 검사를 강화하고 연결이 바뀌면 이전 수치를 지웁니다. [아이폰 응답](docs/phone.md)은 별도 단축어와 연결된 핫스팟, 열린 앱 화면이 필요한 실험 기능입니다.

</div>

<img src="docs/v310/ko-home.jpg" width="23%" alt="PadLink 3.1 · ko-home"> <img src="docs/v310/night-home.jpg" width="23%" alt="PadLink 3.1 · night-home"> <img src="docs/v310/ko-settings.jpg" width="23%" alt="PadLink 3.1 · ko-settings"> <img src="docs/v310/dark.jpg" width="23%" alt="PadLink 3.1 · dark">

<details>
<summary>태블릿 가로 화면 보기</summary>

![PadLink 3.1 가로 화면](docs/v310/night-wide.jpg)

</details>

[PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) · `com.ukbuild.padlink` · 51 · [JSON](update-v2.json)

SHA-256 `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249`

<details>
<summary>이전 버전의 변경 사항</summary>

### [PadLink 3.0.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.0.0)

2.x 정식판은 삭제 없이 업데이트할 수 있습니다. **업데이트 → 업데이트 확인**에서 설치를 승인하세요.

<div align="left">

- **설정 → 동작 · 자동화 → 스마트**에서 집·회사 Wi-Fi와 차량 블루투스를 지정하고, 요일과 조용한 시간을 설정하세요. 조건 테스트로 자동 실행 여부를 확인할 수 있습니다. 수동으로 끈 뒤에는 자동화 일시정지를 풀어도 차단 시간이 유지됩니다.
- 핫스팟 탭에서 아이폰 전환, 월별 사용량과 CSV 내보내기, 연결 시간과 속도 그래프를 지원합니다. 등록된 Wi-Fi 사용 중 관측한 기기 전체 추정치이며 VPN과 측정 공백은 제외됩니다.
- 가로 화면 2열 배치, OLED 검정 테마, 하단 바와 위젯 조절, 암호화 설정 백업을 추가했습니다. **예약·연동**에서 백업할 때 암호를 따로 보관하세요. 분실하면 복원할 수 없습니다.
- [아이폰 상태 응답 설정](docs/phone.md)은 선택 사항입니다. 실험 기능으로, 별도 단축어와 연결된 핫스팟, 열린 PadLink 화면이 필요합니다.

</div>

## 1.6.0 · 최근 앱에서 숨기기

**설정 → 동작 · 자동화 → 최근 앱에서 PadLink 숨기기**

최근 앱을 정리할 때 실수로 PadLink를 밀어 닫는다면 이 옵션을 켜세요. 기본값은 **꺼짐**입니다. 켜면 작업 전환 화면에서 카드가 사라지고, 끄면 다시 표시됩니다. 앱 아이콘은 그대로 남습니다.

추가 권한은 필요 없습니다. 이 설정만으로 백그라운드 실행이 보장되지는 않습니다. 기기에서 숨기기를 지원하지 않으면 안내가 뜨고 스위치가 꺼집니다.

<img src="docs/160/ko.jpg" width="320" alt="최근 앱에서 숨기기">

[릴리즈 노트](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.6.0)

<details>
<summary>이전 버전 변경 내역</summary>

## 1.5.0 · 화면이 꺼져도 블루투스 연결 유지

**설정 → 동작 · 자동화 → 스마트 잠금 연결 유지**

아이폰을 먼저 선택하세요. 화면을 끌 때 가상 키보드 연결이 자주 끊긴다면 이 옵션을 켜세요. **기본값은 꺼짐**입니다. OPPO·ColorOS처럼 연결이 안정적인 기기는 그대로 두세요.

20초마다 키 입력이 없는 신호를 보냅니다. 연결이 끊기면 3초, 10초, 30초 간격으로 재연결을 시도합니다. 아이폰의 잠금을 해제하는 기능은 아닙니다.

| 화면 · 테마 | 동작 · 자동화 | 다크 모드 |
| :---: | :---: | :---: |
| ![화면 · 테마](docs/150/ko-display.jpg) | ![동작 · 자동화](docs/150/ko-auto.jpg) | ![다크 모드](docs/150/ko-dark.jpg) |

아이폰을 바꾸거나 연결을 종료할 때 블루투스 연결이 중복으로 등록되는 문제를 수정했습니다. 앱을 업데이트한 후에는 자동화와 예약한 자동 끄기 타이머를 복원합니다.

[릴리즈 노트](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.5.0)

[PadLink 1.4.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v1.4.0)

### PadLink 1.3.x

충전·화면 켜짐·재부팅에 맞춰 핫스팟을 켜고, 알림에서 끄거나 다시 켤 수 있습니다. 자동 재연결과 최근 실행 기록도 지원합니다.

### PadLink 1.2.0

| 리퀴드 글래스 | 클래식 |
| :---: | :---: |
| ![리퀴드 글래스](docs/liquid.jpg) | ![클래식](docs/classic.jpg) |

위젯은 리퀴드 글래스와 클래식 중에서 선택하고 크기와 버튼 불투명도를 조절할 수 있습니다.

<details>
<summary>PadLink 1.1.0</summary>

시스템 언어에 맞춘 화면과 위젯 스타일, 최근 실행 기록을 추가했습니다.

</details>

</details>

</details>

PadLink는 안드로이드 스마트폰이나 태블릿을 **가상 블루투스 키보드**로 연결합니다. PadLink가 단축키를 보내면 아이폰의 전체 키보드 접근이 등록된 단축어를 실행합니다. 핫스팟을 켠 뒤에는 안드로이드 기기에서 Wi-Fi를 선택하세요.

| 메인 | 홈 위젯 |
| :---: | :---: |
| ![메인](docs/150/home.jpg) | ![홈 위젯](docs/widget.jpg) |

> [!IMPORTANT]
> 최초 한 번은 아이폰에서 단축어를 추가하고 키를 등록해야 합니다. PadLink가 전송한 키를 아이폰이 실행했는지는 앱에서 확인할 수 없습니다. 잠금 상태에서 실행되거나 Wi-Fi가 자동 연결된다는 보장은 없습니다.

<details>
<summary>기능과 설정 더 보기</summary>

| 탭 | 주요 기능 |
| --- | --- |
| 핫스팟 | 아이폰 선택 및 켜기·끄기 단축키 전송 |
| 사용법 | 아이폰 단축어 설정과 키 등록 안내 |
| 업데이트 | 새 버전 확인 및 설치, 개발자 프로필과 프로젝트 소개 |
| 설정 | 화면 · 테마 / 동작 · 자동화 / 연결 확인 / 빠른 실행 |

하단 아이콘은 왼쪽부터 **핫스팟 · 사용법 · 업데이트 · 설정** 순서입니다. 아이콘을 누르거나 좌우로 밀어 이동하세요. 길게 누르면 메뉴 이름이 보이고, 새 버전이 있으면 업데이트 아이콘에 빨간 점이 표시됩니다. 업데이트 탭에서 [WaraGe 프로필](https://github.com/WaraGe)과 [프로젝트 소개](https://github.com/WaraGe/Iphone_Android_Nonstophotspot#readme)를 열 수 있습니다.

**설정 → 화면 · 테마 → 아이콘**에서 원하는 그림을 누르면 홈 화면 아이콘이 바뀝니다. 체크 표시가 현재 아이콘입니다. 처음 모습으로 돌아가려면 **오로라 링크**를 선택하세요.

**설정 → 화면 · 테마**에서 기본값인 자동을 선택하면 시스템 테마를 따릅니다. 켜기와 끄기는 시스템과 독립적으로 동작하며 다음 실행에도 유지됩니다.
 
**설정 → 화면 · 테마 → 글꼴**에서 32 MB 이하의 TTF 또는 OTF 파일을 선택하고 미리보기를 확인한 뒤 적용합니다. 글꼴은 앱 안에만 저장됩니다. 시스템 기본으로 복원할 수 있습니다. 파일 선택 시 앱을 벗어나면 키보드를 다시 연결해야 할 수 있습니다.

새 버전을 찾으면 팝업에서 **업데이트** 또는 **나중에**를 선택하세요. 같은 버전의 팝업은 앱 프로세스가 유지되는 동안 한 번만 표시됩니다.

**처음 한 번** 핫스팟 탭에서 아이폰을 선택하세요. 키보드 연결에 성공하면 그 기기의 블루투스 주소와 이름을 앱 안에 저장합니다.

<div align="left">

- 메인이나 위젯에서 **켜기·끄기**를 누르면 기억한 기기에 연결한 뒤 요청한 단축키를 한 번 전송합니다. 앱을 열기만 하면 단축키를 보내지 않습니다.
- **바로 연결**은 단축키를 보내지 않고 키보드만 연결합니다. 저장된 아이폰이 페어링 목록에 없으면 다시 선택합니다.
- **설정 → 연결 확인 → 기기 변경**에서 새 기기를 선택하세요. **기억 지우기**는 앱의 기기 기록을 지우고 키보드 연결을 종료합니다. 시스템 페어링과 Wi-Fi 등록은 유지됩니다.

</div>

연결한 뒤 **설정 → 연결 확인**에서 ‘단축키 전송 준비 완료’를 확인하세요. O+ Connect의 알림 연결과 PadLink의 블루투스 키보드 연결은 별개입니다. 앱 내 탭을 이동해도 키보드 세션은 유지됩니다.

</details>

<a id="setup"></a>

## 처음 설정하기

| 준비물 | 확인할 내용 |
| --- | --- |
| 스마트폰 또는 태블릿 | Android 9 이상, 블루투스 HID 장치 모드 지원 |
| 아이폰 | 개인용 핫스팟을 지원하는 요금제, 단축어 앱, 전체 키보드 접근 |

### 1. 아이폰에 단축어 추가

아이폰에서 아래 두 링크를 열어 단축어를 각각 추가하세요. 안드로이드 기기에서는 **사용법 → 켬 QR 코드 / 끔 QR 코드**를 아이폰 카메라로 스캔하세요. 이미 등록했다면 이 단계는 건너뛰세요. 단축키 등록은 [3단계](#keys)에서 따로 진행합니다.

[![핫스팟 켜기](docs/shortcut-ko-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![핫스팟 끄기](docs/shortcut-ko-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<details>
<summary>직접 만들기</summary>

<div align="left">

1. **단축어 → +** 에서 ‘개인용 핫스팟 설정’을 검색합니다.
2. 동작을 **켬**으로 지정하고 이름을 ‘개인용 핫스팟 켬’으로 저장합니다.
3. 같은 방법으로 **끔**을 지정한 ‘개인용 핫스팟 끔’을 만듭니다.
4. 두 단축어를 직접 실행해 아이폰 설정에서 ‘다른 사람의 연결 허용’이 바뀌는지 확인합니다.

</div>

</details>

### 2. 안드로이드 기기를 가상 키보드로 연결하기

<div align="left">

1. 두 기기를 블루투스로 페어링합니다. 이미 페어링했다면 기존 연결을 유지하세요.
2. 안드로이드 기기에 [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk)를 설치합니다. [릴리즈 페이지](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/v3.1.0)에서도 받을 수 있습니다.
3. PadLink에서 **아이폰 선택**을 누르고 주변 기기 권한을 허용합니다. 필요하면 아이폰 선택을 다시 누릅니다.
4. 목록에서 아이폰을 선택하고 **가상 키보드 연결됨**이 표시될 때까지 앱을 열어 둡니다.

</div>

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

<div align="left">

- **홈 위젯**에서 켜기 또는 끄기를 직접 누르세요. 기존 위젯이 계속 앱을 열면 위젯을 삭제한 뒤 다시 추가하세요.
- **제어센터 타일**은 처음엔 켜기를 요청합니다. 이후 마지막으로 전송에 성공한 명령의 반대 동작을 요청합니다. 아이폰에서 직접 상태를 바꾼 경우 위젯에서 원하는 동작을 지정하세요.
- **활성 표시**는 명령 처리 중이거나 등록한 Wi-Fi 연결을 기다린다는 뜻입니다. 아이폰에서 핫스팟이 실제로 켜졌는지는 확인할 수 없습니다.
- **Wi-Fi 대기**는 켜기 전송 후 최대 90초입니다. 등록된 Wi-Fi에 연결되면 두 곳의 강조 표시가 해제됩니다. 대기 중 위젯의 끄기나 타일을 누르면 끄기를 요청할 수 있습니다.
- **실행 조건**은 주변 기기 권한과 블루투스입니다. 등록한 Wi-Fi 확인에는 정확한 위치 권한과 위치 기능이 필요합니다. Wi-Fi를 등록하지 않았거나 위치 확인이 제한되면 전송 결과만 표시합니다. 기기에 따라 백그라운드 키보드 등록이 제한될 수 있습니다.

</div>

### 핫스팟 연결 시 키보드 자동 종료

**핫스팟 → 핫스팟 연결 시 키보드 자동 종료 → Wi-Fi 선택**에서 아이폰 핫스팟에 연결한 다음 **현재 Wi-Fi 등록**을 누르고 이름을 확인합니다. Android에서 Wi-Fi 이름을 확인하려면 정확한 위치 권한과 위치 기능이 필요합니다. 비밀번호는 저장하지 않습니다. 등록 후에는 네트워크 이름 옆 스위치로 자동 종료를 켜거나 끌 수 있습니다.

앱을 열어 둔 상태에서 등록한 Wi-Fi 이름과 일치하고 IPv4 주소를 받으면 PadLink 키보드만 종료합니다. 같은 이름의 다른 네트워크와 구분할 수 없으므로 고유한 이름을 사용하세요. 이미 핫스팟에 연결된 상태에서 키보드를 다시 연결하면 끄기 단축키를 보낼 수 있습니다. 백그라운드로 전환하면 기존처럼 키보드 세션이 종료될 수 있습니다.

안드로이드 기기의 Wi-Fi 목록에서 아이폰을 선택하세요. 처음 연결할 때는 아이폰의 핫스팟 암호가 필요합니다. 빠른 실행 서비스는 요청이 끝나면 키보드 등록을 해제합니다.

## 인앱 업데이트

**v2.0부터** 앱을 열 때 [버전 정보](update-v2.json)를 확인합니다. 자동 확인은 업데이트 탭에서 끌 수 있습니다. 인터넷이 없어도 블루투스 버튼을 사용할 수 있습니다.

<div align="left">

1. 새 버전 배너 또는 **업데이트 → 업데이트 설치**를 누르세요. 앱 내부에서 다운로드 진행률을 표시합니다.
2. SHA-256, 패키지명, 버전과 기존 앱 서명이 일치하는지 검사합니다. 파일은 앱 전용 캐시에 저장됩니다.
3. 처음이라면 시스템 설정에서 PadLink의 ‘이 출처 허용’을 켜고 돌아와 설치를 승인하세요. 취소했다면 **설치 계속하기**로 재시도할 수 있습니다.

</div>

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
<summary><strong>PadLink에서 아이폰이 보이지 않거나 연결이 끊겨요.</strong></summary>

주변 기기 권한과 블루투스 페어링을 확인하세요. PadLink를 다른 화면으로 전환하면 키보드 등록이 해제될 수 있습니다. 다시 열고 바로 연결 또는 아이폰 선택을 누르세요. 다른 가상 키보드 앱과 동시 사용하거나 안드로이드 기기에 외장 키보드를 연결해 쓰는 경우 충돌할 수 있습니다.

</details>

<a id="build"></a>

## 직접 빌드

JDK 17, Android SDK Platform 35, Build Tools 35.0.0 및 zip을 준비하고 ANDROID_HOME을 지정합니다. Linux 또는 Bash 환경에서 실행하세요.

<div align="left">

```bash
bash build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks /path/to/your.jks --out local.apk unsigned.apk
```

</div>

소스에서 직접 서명한 버전과 공식 릴리즈의 서명이 다르면 서로 덮어 설치할 수 없습니다. 배포용 개인 키는 저장소에 포함하지 않습니다.

### 릴리즈 관리

<div align="left">

- 매 릴리즈에 [변경 내역 템플릿](.github/RELEASE_TEMPLATE.md)을 사용해 한국어, 영어, 중국어 간체, 일본어, 러시아어로 같은 변경 사항과 주의점을 작성합니다. README 다섯 언어의 다운로드 링크와 검증 정보도 함께 갱신합니다.

</div>

<div align="left">

- AndroidManifest.xml 버전 이름과 코드를 올리고 앱 화면의 버전 표기를 갱신합니다.
- 기존 인증서로 서명한 파일을 GitHub 릴리즈에 올립니다. 예를 들어 태그가 v3.1.0라면 파일명은 PadLink-3.1.0.apk입니다.
- 릴리즈 파일을 확인한 다음 main의 update-v2.json을 한 줄 JSON으로 갱신하세요. versionCode는 이전보다 큰 정수, version은 v를 제외한 문자열, sha256은 최종 APK의 소문자 해시입니다.

</div>

### 배포 파일 확인

| 항목 | 값 |
| --- | --- |
| 패키지 | `com.ukbuild.padlink` |
| APK | [PadLink-3.1.0.apk](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v3.1.0/PadLink-3.1.0.apk) |
| SHA-256 | `1e47a9c61e374e80eeefcadda74fd83ccf08890e89538b8b891536acffa82249` |

### 참고 문서

[Apple 전체 키보드 접근](https://support.apple.com/ko-kr/guide/iphone/ipha4375873f/ios) · [Android BluetoothHidDevice](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)

</div>
