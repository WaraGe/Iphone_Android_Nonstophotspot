<div align="center">

[한국어](README.md)　·　[English](README.en.md)　·　[简体中文](README.zh-CN.md)　·　[日本語](README.ja.md)　·　[Русский](README.ru.md)

<img src="res/mipmap-xxxhdpi/aurora.webp" width="92" alt="PadLink">

# PadLink

[Скачать APK · v1.0.0](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases/download/v1.0.0/PadLink-1.0.0.apk)

[![Включить точку доступа](docs/shortcut-ru-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Выключить точку доступа](docs/shortcut-ru-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

<p align="center"><a href="https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125"><img src="res/drawable-nodpi/hotspot_on.png" width="132" alt="Включить точку доступа QR"></a>　<a href="https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5"><img src="res/drawable-nodpi/hotspot_off.png" width="132" alt="Выключить точку доступа QR"></a></p>
<p align="center"><sub>Включить точку доступа　　·　　Выключить точку доступа<br>Отсканируйте QR-коды камерой iPhone.</sub></p>

</div>

Управляйте режимом модема iPhone со смартфона или планшета Android.

## v1.1.0 в разработке

- Автоматический выбор языка системы и пять языков вручную (для остальных — английский)
- Четыре вкладки настроек, объединение шрифтов и значков
- Улучшенный прозрачный виджет, история действий и диагностика
- Текущая стабильная версия — v1.0.0. Снимки экрана также относятся к ней.

## Возможности

PadLink использует устройство Android 14+ как виртуальную Bluetooth-клавиатуру и отправляет сочетания клавиш на iPhone. Поддерживаются плитка быстрых настроек, виджет и обновление приложения.

| Светлая тема | Тёмная тема | Быстрый доступ | Виджет |
|---|---|---|---|
| ![](docs/home.jpg) | ![](docs/dark.jpg) | ![](docs/quick.jpg) | ![](docs/widget.jpg) |

## Первоначальная настройка

[![Включить точку доступа](docs/shortcut-ru-on.svg)](https://www.icloud.com/shortcuts/b7cc111f6c814d4a82384d76876b9125)　[![Выключить точку доступа](docs/shortcut-ru-off.svg)](https://www.icloud.com/shortcuts/1b438c12e0ba418ab6820beef6da96b5)

1. Добавьте обе команды включения и выключения на iPhone по ссылкам выше.
2. Включите полный клавиатурный доступ в настройках универсального доступа iPhone.
3. Выполните сопряжение по Bluetooth и выберите iPhone в PadLink.
4. Назначьте Ctrl + Shift + 1 для включения и Ctrl + Shift + 2 для выключения в разделе команд полного клавиатурного доступа.
5. Разблокируйте iPhone для проверки и подключитесь к его точке доступа в настройках Wi-Fi Android.

PadLink подтверждает отправку клавиш, но не выполнение команды на iPhone. Автоматическое подключение не гарантируется.

## Сборка и подробности

Используйте JDK 17, Android SDK 35 и Build Tools 35.0.0, затем выполните `bash build.sh`. Для обновления установленного приложения необходим прежний ключ подписи.

[Подробное руководство на английском](README.en.md) · [Релизы](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/releases) · [Сообщить о проблеме](https://github.com/WaraGe/Iphone_Android_Nonstophotspot/issues)
