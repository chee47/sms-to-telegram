# SMS Forwarder

Android-приложение, которое с явного согласия пользователя пересылает входящие SMS в Telegram через Bot API.

## Возможности

- Получение входящих SMS (BroadcastReceiver)
- Пересылка через Telegram Bot API (HTTPS, без сторонних Telegram-SDK)
- Простая настройка прямо в приложении
- Включение/выключение пересылки в один клик
- Кнопка тест-подключения перед включением
- Запрос разрешений с понятным UI

## Как настроить

### 1. Создайте Telegram-бота

1. Откройте [@BotFather](https://t.me/BotFather) → команда `/newbot`
2. Придумайте имя и username бота
3. Скопируйте токен вида: `1234567890:ABCDefGHI...`

### 2. Узнайте ваш Chat ID

- Напишите любое сообщение своему боту
- Откройте в браузере: `https://api.telegram.org/bot<ТОКЕН>/getUpdates`
- Найдите поле `"id"` внутри `"chat"` — это ваш Chat ID
- Или напишите боту [@userinfobot](https://t.me/userinfobot)

### 3. Настройте приложение

1. Установите APK на устройство
2. Введите токен бота и Chat ID
3. Нажмите **Сохранить настройки**
4. Нажмите **Отправить тестовое сообщение** — убедитесь, что в Telegram пришло сообщение
5. Включите переключатель **Пересылка SMS**
6. При запросе разрешений — разрешите доступ к SMS

## Сборка

```bash
# Откройте проект в Android Studio (File → Open → папка sms-to-telegram)
# Android Studio синхронизирует Gradle автоматически

# Или через командную строку:
./gradlew assembleDebug
```

APK будет в: `app/build/outputs/apk/debug/app-debug.apk`

## Требования

| Параметр | Значение |
|---|---|
| Минимальный Android | 5.0 (API 21) |
| Целевой Android | 14 (API 34) |
| Язык | Kotlin |
| Разрешения | RECEIVE_SMS, READ_SMS, INTERNET |

## Структура проекта

```
app/src/main/
├── java/com/smsforwarder/
│   ├── MainActivity.kt       — главный экран, настройки, UI
│   ├── SmsReceiver.kt        — BroadcastReceiver для SMS_RECEIVED
│   ├── TelegramSender.kt     — отправка через Telegram Bot API (OkHttp)
│   └── SettingsManager.kt    — хранение токена и Chat ID (SharedPreferences)
├── res/
│   ├── layout/activity_main.xml
│   └── values/{strings, colors, themes}.xml
└── AndroidManifest.xml
```

## Безопасность и конфиденциальность

- Токен бота и Chat ID хранятся **только локально** на устройстве в приватных SharedPreferences
- Данные SMS передаются **только на серверы Telegram** (HTTPS, без промежуточных серверов)
- Пересылка работает **только пока включён переключатель** — явное согласие пользователя
- Получать наш broadcast может **только Android-система** (`android:permission="BROADCAST_SMS"`)
- `allowBackup="false"` — резервная копия данных приложения отключена
