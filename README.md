# owner-lib

Пример настройки Selenium через OWNER. Для компиляции и запуска тестов Gradle использует JDK 21. Тест открывает главную страницу GitHub.

## Запуск

Системное свойство `env` выбирает один из двух файлов в `src/test/resources`.

| Команда | Файл | Браузер |
| --- | --- | --- |
| `./gradlew test -Denv=local` | [local.properties](src/test/resources/local.properties) | Локальный Chrome. Версия определяется автоматически |
| `./gradlew test -Denv=remote` | [remote.properties](src/test/resources/remote.properties) | Chrome 160.0 через RemoteWebDriver на Selenoid |

OWNER ищет файл `${env}.properties`. Если параметр не задан или файл не найден, используется `local.properties`. В IntelliJ IDEA при запуске через JUnit укажите `-Denv=remote` в VM options для удалённого запуска.

## Доступ к Selenoid

Учебный сервер требует авторизацию. Один раз задайте переменную окружения `SELENOID_URL` в настройках запуска IDE или через Jenkins Credentials. Формат адреса — `https://LOGIN:PASSWORD@selenoid.qa.guru/wd/hub`. Не сохраняйте пароль в репозитории. Для сервера без авторизации достаточно указать его адрес в `remote.properties`.

## Параметры

- `browser` выбирает CHROME или FIREFOX.
- `browserVersion` задаёт версию браузера. Значение `auto` оставляет выбор версии драйверу. Локально нужна установленная версия браузера, на Selenoid — доступный образ.
- `remote` определяет, создавать ли RemoteWebDriver.
- `remoteUrl` задаёт адрес Selenoid. Переменная окружения `SELENOID_URL` имеет приоритет над адресом из файла.

Для разового изменения параметра можно указать системное свойство, например `./gradlew test -Denv=remote -DbrowserVersion=159.0`.
