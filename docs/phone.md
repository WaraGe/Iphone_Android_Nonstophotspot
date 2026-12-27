# PadLink 3.0.0 · iPhone 상태 응답 (실험)

기존 켜기·끄기 단축어는 그대로 사용할 수 있습니다. 배터리를 태블릿에 보내려는 경우에만 아래 단축어를 따로 만드세요.

1. 태블릿을 본인 아이폰의 개인용 핫스팟에 연결하고 PadLink에 해당 Wi-Fi를 등록합니다. 태블릿 화면을 켜고 PadLink를 열어 두세요.
2. 핫스팟 탭 아래 **응답 수신 켜기 → 단축어 설정**을 누릅니다. `http://`부터 끝까지가 개인 URL입니다. 앞의 POST는 제외합니다. 주소에 `<PadLink IP>`가 뜨면 Wi-Fi 이름과 권한을 먼저 확인하세요.
3. 아이폰 단축어 앱에서 새 단축어에 **배터리 잔량 가져오기**와 **URL 내용 가져오기** 동작을 순서대로 넣습니다. URL에 위 주소를 넣고 메서드는 **POST**, 요청 본문은 **JSON**으로 선택합니다.
4. 숫자 필드 `battery`에 첫 동작의 배터리 잔량 변수를 넣습니다. 퍼센트 기호는 넣지 마세요. 예를 들어 75%이면 `{"battery":75}`를 보냅니다.
5. 단축어를 실행하고 로컬 네트워크 접근 요청이 나오면 허용하세요. 성공 시 아이폰은 OK를 받고 태블릿에 잔량이 5분간 표시됩니다. 연결 후 주소가 달라지면 단축어도 고치세요.

선택 필드로 충전 중 여부 `charging`, 저전력 모드 `low`는 참·거짓으로, `result`는 `ok`, `on`, `off`, `error` 중 하나로 보냅니다. 실제 값을 모르면 생략하세요. 충전기 연결이나 저전력 모드 변경 자동화로 실행해도 수신 조건은 같습니다. 표시되는 결과는 단축어가 보낸 값입니다. 핫스팟을 이미 끈 뒤에는 이 경로로 종료를 확인할 수 없습니다.

**개인 URL을 공유하지 마세요.** 암호화되지 않은 로컬 HTTP를 쓰므로 신뢰하는 개인 핫스팟에서만 사용하세요. 등록된 Wi-Fi의 IPv4 게이트웨이에서 온 상태 요청만 받습니다. 아이폰이 태블릿으로 접속할 수 없는 환경에서는 실패할 수 있습니다. 수신을 껐다 켜면 URL이 바뀝니다. 외부 포트 개방은 필요 없습니다.

[Apple 단축어의 API 요청](https://support.apple.com/ko-kr/guide/shortcuts/apd58d46713f/ios) · [자동화 트리거](https://support.apple.com/ko-kr/guide/shortcuts/apde31e9638b/ios)

## English

Connect to your trusted, registered iPhone hotspot. Keep PadLink in the foreground. Enable replies and open shortcut setup. In a separate iOS shortcut, get the battery level, then use **Get Contents of URL** with the private URL shown in PadLink (omit the POST prefix). Choose POST and JSON. Set the numeric field `battery` to the battery variable (0–100). Allow local network access if prompted. Expect OK and a five-minute reading. Local HTTP is unencrypted. Keep the URL private and refresh it after IP changes or re-enabling replies. No feedback is possible once disconnected.

## 简体中文

仅在已登记的可信 iPhone 热点上使用。保持 PadLink 在前台，开启接收并查看专用网址。在快捷指令中获取电池电量，再用“获取 URL 内容”以 POST 发送 JSON，数字字段 `battery` 选择电量变量。HTTP 未加密，请勿分享网址。断开后无法接收。

## 日本語

登録済みの信頼できる iPhone のテザリングに接続し、PadLink を前面にして受信を有効にします。ショートカットでバッテリー残量を取得し、「URL の内容を取得」で専用 URL に JSON を POST します。数値項目 `battery` に残量の変数を指定します。HTTP は暗号化されません。URL は共有しないでください。切断後は受信できません。

## Русский

Подключитесь к своей сохранённой точке доступа iPhone. Оставьте PadLink на экране и включите приём. В приложении «Команды» получите заряд батареи и отправьте его через «Получить содержимое URL» на личный адрес из PadLink. Выберите POST, JSON и числовое поле `battery` с переменной заряда. HTTP не шифруется. Не делитесь адресом. После отключения ответ не придёт.
