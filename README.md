# java_weather

Консольный сервис на Java, который получает прогноз погоды из API Яндекс.Погоды и выводит:

- полный JSON-ответ сервиса «как есть»;
- текущую температуру (`fact.temp`);
- среднюю температуру по прогнозу за N суток (среднее арифметическое `forecasts[*].parts.day.temp_avg`).

## Требования

- JDK 17+ (разработано и проверено на JDK 21);
- API-ключ Яндекс.Погоды — получить можно по инструкции: https://yandex.ru/dev/weather/doc/ru/concepts/how-to

Gradle устанавливать не нужно — в репозитории есть Gradle Wrapper (`gradlew` / `gradlew.bat`).

## Настройка

1. Скопируйте `.env_example` в `.env`:

   ```
   cp .env_example .env
   ```

2. Вставьте свой ключ в `.env`:

   ```
   YANDEX_WEATHER_KEY=ваш_ключ
   ```

   Альтернатива: задать ключ в переменной окружения `YANDEX_WEATHER_KEY` — она имеет приоритет над `.env`.

## Запуск

Windows:

```
gradlew.bat run
```

Linux / macOS:

```
./gradlew run
```

При запуске программа спросит координаты точки (пустой ввод — Москва по умолчанию):

```
Введите широту (lat) [55.75]: 59.94
Введите долготу (lon) [37.62]: 30.31
```

## Как это работает

- Выполняется GET-запрос к `https://api.weather.yandex.ru/v2/forecast?lat=...&lon=...&limit=7` с заголовком `X-Yandex-Weather-Key` (встроенный `java.net.http.HttpClient`, без внешних HTTP-библиотек).
- Тело ответа выводится в консоль без изменений.
- JSON разбирается через Jackson (`ObjectMapper.readTree`): извлекаются `fact.temp` и `forecasts[*].parts.day.temp_avg` за первые `limit` суток, считается среднее арифметическое.

## Структура проекта

```
├── .env_example          ← шаблон файла с ключом
├── build.gradle          ← зависимости (Jackson) и настройки сборки
├── settings.gradle
├── gradlew / gradlew.bat ← Gradle Wrapper
├── gradle/wrapper/       ← файлы Wrapper (включая gradle-wrapper.jar)
└── src/main/java/weather/Main.java
```
