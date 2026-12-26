<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink Lab 2.0.0

[**PadLink Lab 2.0.0 · APK ↓**](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/lab-v2.0.0/PadLink-Lab-2.0.0.apk) · [Настройка и использование](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/blob/lab/README.ru.md#setup) · [GitHub Release](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/tag/lab-v2.0.0)

Android 9+ · `com.ukbuild.padlinklab` · 37

<img src="docs/lab200/home.jpg" width="29%" alt="PadLink Lab · home"> <img src="docs/lab200/smart.jpg" width="29%" alt="PadLink Lab · smart"> <img src="docs/lab200/schedule.jpg" width="29%" alt="PadLink Lab · schedule">

</div>

**Уже установлена Lab 2.0.0?** Один раз установите APK поверх неё вручную. Начиная со сборки 37 Lab проверяет обновления при запуске. Нажмите кнопку обновления и подтвердите установку в Android. Автопроверка отключается на вкладке обновлений.

Lab ставится рядом с версией 1.6.0. Отключите автоматизацию и поддержку связи в старом приложении, отсоедините клавиатуру и заново выберите iPhone и Wi-Fi в Lab.

- На главном экране есть подсказки по подключению. Виджет показывает время соединения и оценку трафика всего устройства.
- В разделе **Настройки → Поведение · Автоматизация → Авто** доступны правила Wi-Fi, пауза и таймер. В разделе **План и связь** доступны расписание, резервная копия JSON и Tasker/MacroDroid.
- Исправлены зависание подключения и повторное подключение после остановки клавиатуры. Запрос отключения при блокировке можно повторить из уведомления.

[Update](docs/lab200/update.jpg) · SHA-256 `5dc8fb71fa24ece2a4a65b9d116cec8d01ab351842e5e96725ea419e1bebfd3c`

<a id="setup"></a>

## Первоначальная настройка

[![Включить точку доступа](docs/shortcut-ru-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Выключить точку доступа](docs/shortcut-ru-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

1. Добавьте обе команды включения и выключения на iPhone по ссылкам выше.
2. Включите полный клавиатурный доступ в настройках универсального доступа iPhone.
3. Выполните сопряжение по Bluetooth и выберите iPhone в PadLink.
4. Назначьте Ctrl + Shift + 1 для включения и Ctrl + Shift + 2 для выключения в разделе команд полного клавиатурного доступа.
5. Разблокируйте iPhone для проверки и подключитесь к его точке доступа в настройках Wi-Fi Android.

PadLink подтверждает отправку клавиш, но не выполнение команды на iPhone. Автоматическое подключение не гарантируется.
