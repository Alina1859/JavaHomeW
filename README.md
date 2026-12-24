# Book Club · API- и UI-тесты

**35 тестов** проверяют регистрацию, вход, профиль пользователя, работу с клубами и отзывами на [учебном стенде Book Club](https://book-club.qa.guru). Из них 26 обращаются к API напрямую, а 9 выполняют пользовательские действия в браузере.

[Быстрый старт](#быстрый-старт) · [Покрытие](#покрытие) · [Структура проекта](#структура-проекта) · [Jenkins и Selenoid](#jenkins-и-selenoid) · [Отчёты](#отчёты) · [Swagger](https://book-club.qa.guru/api/v1/docs/swagger/)

## Быстрый старт

Для запуска нужны **JDK 21** и доступ к стенду. Для локальных UI-тестов нужен Chrome. [Gradle Wrapper](gradle/wrapper/gradle-wrapper.properties) скачает Gradle 9.6.0 при первом запуске. Выполняйте команды из корня проекта. В Windows используйте `gradlew.bat` вместо `./gradlew`.

> Тесты выполняют реальные запросы, создают пользователей, клубы и отзывы. После прогона тестовые пользователи остаются на стенде. Используйте только среду, где разрешено создавать, изменять и удалять тестовые данные.

Весь набор с очисткой предыдущих результатов и запуском Chrome без окна

```bash
./gradlew clean test -Dheadless=true
```

### Выбор тестов

| Что запустить | Команда |
| --- | --- |
| Все тесты с видимым браузером | `./gradlew clean test` |
| Только API, без браузера | `./gradlew test --tests "tests.api.*"` |
| Только UI с видимым браузером | `./gradlew test --tests "tests.ui.*"` |
| API-тесты клубов | `./gradlew test --tests tests.api.ClubApiTests` |
| Один API-тест | `./gradlew test --tests tests.api.ClubApiTests.updateClubDescriptionTest` |
| Проверка прав на удаление отзыва | `./gradlew test --tests tests.api.ReviewsApiTests.deleteAnotherUserReviewTest` |
| Публикация отзыва в браузере | `./gradlew test --tests tests.ui.ReviewsUiTests.publishReviewTest` |

При повторном запуске без `clean` в `build/allure-results` могут остаться результаты предыдущих запусков. Для отчёта по одному прогону используйте `clean test`.

## Покрытие

### API · 26 тестов

| Класс | Тестов | Что проверяется |
| --- | ---: | --- |
| [RegistrationApiTests](src/test/java/tests/api/RegistrationApiTests.java) | 3 | Создание пользователя, занятый логин и отсутствие логина |
| [LoginApiTests](src/test/java/tests/api/LoginApiTests.java) | 3 | Получение access- и refresh-токенов, неверный пароль и отсутствие пароля |
| [LogoutApiTests](src/test/java/tests/api/LogoutApiTests.java) | 2 | Отзыв refresh-токена и выход без токена |
| [UpdateUserApiTests](src/test/java/tests/api/UpdateUserApiTests.java) | 2 | Сохранение имени после PATCH и отказ при некорректном email |
| [ClubApiTests](src/test/java/tests/api/ClubApiTests.java) | 10 | Список и пагинация, обязательные поля, создание с авторизацией и без неё, чтение, PUT, PATCH и удаление |
| [ReviewsApiTests](src/test/java/tests/api/ReviewsApiTests.java) | 6 | Создание, чтение, изменение оценки, удаление и права доступа |

### UI · 9 тестов

| Класс | Тестов | Что проверяется |
| --- | ---: | --- |
| [RegistrationUiTests](src/test/java/tests/ui/RegistrationUiTests.java) | 1 | Регистрация через браузер и проверка логина в профиле |
| [LoginUiTests](src/test/java/tests/ui/LoginUiTests.java) | 1 | Вход через браузер и проверка логина в профиле |
| [ClubUiTests](src/test/java/tests/ui/ClubUiTests.java) | 4 | Создание клуба через форму, вступление, выход участника и запрет выхода владельца |
| [ReviewsUiTests](src/test/java/tests/ui/ReviewsUiTests.java) | 3 | Публикация, изменение текста и удаление отзыва в браузере |

UI-сценарии используют API для подготовки данных и проверки сохранённых изменений. Например, в тесте выхода владельца пользователь и клуб создаются через API. В браузере владелец подтверждает выход и видит сообщение об ошибке. Затем тест запрашивает клуб по ID и проверяет, что владелец остался участником.

### Проверки клубов

Все пути указаны относительно `/api/v1`. Методы запросов собраны в [ClubsApiClient](src/test/java/api/ClubsApiClient.java), проверки статусов и схем — в [ClubsSpec](src/test/java/specs/clubs/ClubsSpec.java).

| Запрос | Что проверяют тесты |
| --- | --- |
| `GET /clubs/` | Публичный список, обязательные поля и пагинацию. Поиск по уникальной метке при `page_size=1` проверяет сценарии с одним и двумя клубами. Тесты сверяют точный `count`, ID клубов и ссылки `next` и `previous`. |
| `POST /clubs/` | С токеном сервер возвращает 201, данные книги и ID владельца. Без токена ожидается 401. |
| `GET /clubs/{id}/` | Клуб доступен без авторизации. ID, владелец и данные книги совпадают с ожидаемыми. |
| `PUT /clubs/{id}/` | Сервер заменяет редактируемые поля. Повторный GET подтверждает сохранение новых значений. |
| `PATCH /clubs/{id}/` | Меняется описание. После повторного GET остальные поля, кроме времени изменения, остаются прежними. |
| `DELETE /clubs/{id}/` | Сервер возвращает 204 с пустым телом, а последующий GET по тому же ID возвращает 404. |

### Проверки отзывов

```bash
./gradlew test --tests tests.api.ReviewsApiTests --tests tests.ui.ReviewsUiTests -Dheadless=true
```

Каждый тест получает отдельный клуб через `@Tag(CREATE_CLUB)`. После теста клуб удаляется. [ReviewsApiClient](src/test/java/api/ReviewsApiClient.java) отправляет запросы, а [ReviewsSpec](src/test/java/specs/reviews/ReviewsSpec.java) проверяет статусы и [схему отзыва](src/test/resources/schemas/reviews/review_response_schema.json).

| Запрос | Ожидаемый результат |
| --- | --- |
| POST | 201. В клубе появляется отзыв с указанными текстом, оценкой и числом прочитанных страниц. |
| GET по ID | 200. Данные отзыва доступны без авторизации. |
| PATCH | 200. Новая оценка сохраняется, остальные данные не меняются, кроме даты изменения. |
| DELETE автора | 204 без тела. Повторный GET возвращает 404, список отзывов клуба пуст. |
| DELETE другого участника того же клуба | 403. Отзыв остаётся без изменений. |
| DELETE без токена | 401. Отзыв остаётся без изменений. |

UI-тесты работают с [разделом отзывов](src/test/java/pages/ReviewsSection.java) на странице клуба. После каждого действия результат дополнительно проверяется через API. Для редактирования и удаления исходный отзыв создаётся через API.

## Структура проекта

| Каталог | Назначение |
| --- | --- |
| [tests/api](src/test/java/tests/api) и [tests/ui](src/test/java/tests/ui) | Сценарии JUnit 5. Имена классов заканчиваются на `ApiTests` и `UiTests`. |
| [api](src/test/java/api) | [ApiClient](src/test/java/api/ApiClient.java) объединяет `api.auth`, `api.users`, `api.clubs` и `api.reviews`. Пути запросов собраны в [Routes](src/test/java/api/Routes.java). |
| [specs](src/test/java/specs) и [schemas](src/test/resources/schemas) | Настройки REST Assured, ожидаемые HTTP-статусы и JSON-схемы. Значения полей проверяются через AssertJ в тестах. |
| [models](src/test/java/models) | Java-модели запросов, ответов и сессии браузера. |
| [pages](src/test/java/pages) | Локаторы, действия Selenide и проверки интерфейса. Шаги Page Object отображаются в Allure. |
| [helpers](src/test/java/helpers) | Базовые классы, [генератор данных](src/test/java/helpers/DataGenerator.java) и [тестовые константы](src/test/java/helpers/TestData.java). |
| [allure](src/test/java/allure) и [tpl](src/test/resources/tpl) | Вложения браузера и шаблоны HTTP-запросов и ответов. |

### Подготовка и очистка данных

[BaseApiTest](src/test/java/helpers/BaseApiTest.java) и [BaseUiTest](src/test/java/helpers/BaseUiTest.java) наследуют [BaseTest](src/test/java/helpers/BaseTest.java). Теги `api` и `ui` обозначают тип теста. Для подготовки данных достаточно одного из следующих тегов.

| Тег подготовки | Что готово к началу теста |
| --- | --- |
| Без тега | Уникальный логин. Пользователь ещё не зарегистрирован. |
| `@Tag(REGISTER)` | Пользователь зарегистрирован через API. Можно проверить вход через форму. |
| `@Tag(LOGIN)` | Пользователь зарегистрирован и получил токены. В UI-тесте подготовлена сессия браузера. |
| `@Tag(CREATE_CLUB)` | Выполнены регистрация и вход, создан отдельный клуб `createdClub`. |

Для UI-сценариев с готовой авторизацией [BasePage](src/test/java/pages/BasePage.java) открывает `/favicon.ico` на домене стенда и записывает [сессию](src/test/java/models/localstorage/LocalStorageAuthRequestBody.java) в `localStorage` под ключом `book_club_auth`. Поэтому в браузере сразу открывается нужная страница.

В `BaseTest` для каждого созданного клуба сохраняются его ID и токен владельца. После теста `@AfterEach` пытается удалить каждый клуб, даже если удаление другого завершилось ошибкой. Клуб, удалённый в самом тесте, исключается из очистки. Если UI-тест упал до получения ID, клуб ищется по уникальному названию и ID владельца.

## Jenkins и Selenoid

1. В настройках Git укажите ветку `*/book-club-tests`. На агенте должен быть доступен JDK 21.
2. Выберите Gradle Wrapper из репозитория и задачи `clean test`. Для запуска без графического окружения с установленным Chrome добавьте `-Dheadless=true`.
3. Для удалённого браузера задайте полный URL Selenoid с путём `/wd/hub` в переменной `SELENOID_URL` через Jenkins Credentials. Если задан `-Dremote`, он имеет приоритет. Используйте один способ передачи адреса.
4. Для публикации JUnit укажите `build/test-results/test/*.xml`, для Allure — `build/allure-results`.

### Параметры запуска

| Параметр | По умолчанию | Назначение |
| --- | --- | --- |
| `-DbaseUrl` | `https://book-club.qa.guru` | Адрес стенда без `/api/v1`. Префикс API задан в `BaseTest.setUp()`. |
| `-Dbrowser` | `chrome` | Браузер для UI-тестов |
| `-DbrowserVersion` | Не задана | Версия браузера из доступных на сервере |
| `-DbrowserSize` | `1920x1080` | Размер окна |
| `-Dheadless` | `false` | При `true` браузер работает без окна |
| `-Dremote` | Значение `SELENOID_URL` | Если оба значения отсутствуют, браузер запускается локально |

Пример запуска UI-тестов с заранее заданной `SELENOID_URL`

```bash
./gradlew clean test --tests "tests.ui.*" -Dbrowser=chrome -DbrowserSize=1920x1080
```

## Отчёты

| Результат | Где найти |
| --- | --- |
| HTML-отчёт Gradle | `build/reports/tests/test/index.html` |
| Результаты JUnit | `build/test-results/test/` |
| Исходные данные Allure | `build/allure-results/` |
| Локальный отчёт Allure после генерации | `allure-report/` |

Для просмотра Allure установите Node.js и npm. После прогона выполните из корня проекта

```bash
npm ci
npx allure generate build/allure-results --output allure-report --open --host 127.0.0.1
```

После UI-теста [Attach](src/test/java/allure/Attach.java) прикладывает скриншот, исходный код страницы и логи консоли. При удалённом запуске тесты запрашивают VNC и запись видео. В отчёт добавляется плеер со ссылкой на `/video/<sessionId>.mp4` на сервере Selenoid.

> HTTP-логи и вложения Allure могут содержать пароли и токены. Перед публикацией удалите конфиденциальные данные.
