# Book Club · API- и UI-тесты

20 API-тестов и один UI-тест на Java проверяют регистрацию, авторизацию, профиль пользователя и работу с книжными клубами. Контракт API описан в [Swagger](https://book-club.qa.guru/api/v1/docs/swagger/).

## Запуск

Нужны JDK 17 и доступ к учебному API. Gradle Wrapper при первом запуске скачает Gradle 9.6.0 и зависимости проекта. На Windows используйте `gradlew.bat` вместо `./gradlew`.

Запуск всего набора с очисткой предыдущих результатов

```bash
./gradlew clean test
```

Запуск API-тестов клубов или одного сценария

```bash
./gradlew test --tests tests.ClubsTests
./gradlew test --tests tests.ClubsTests.updateClubDescriptionTest
```

При локальном запуске UI-теста по умолчанию открывается окно Chrome. Для запуска без окна добавьте `-Dheadless=true`.

```bash
./gradlew test --tests tests.ClubTests
```

Для удалённого запуска укажите адрес Selenoid с путём `/wd/hub` в переменной окружения `SELENOID_URL` или через `-Dremote`. Данные доступа храните в секретах CI. На Selenoid по умолчанию включены VNC и запись видео, браузер запускается с окном. Версию выбирайте из доступных на сервере.

```bash
./gradlew test --tests tests.ClubTests -Dbrowser=chrome -DbrowserVersion=157.0 -DbrowserSize=1920x1080
```

По умолчанию тесты обращаются к `https://book-club.qa.guru`. Для другого тестового стенда передайте адрес через `-DbaseUrl` без пути `/api/v1`. Этот путь уже задан в [BaseSpec](src/test/java/specs/BaseSpec.java).

```bash
./gradlew test -DbaseUrl=https://book-club.qa.guru
```

Каждый запуск выполняет реальные HTTP-запросы, даже если исходники не менялись. Тестовые пользователи остаются на стенде. Для запуска выбирайте стенд, на котором можно создавать, изменять и удалять тестовые клубы.

## Покрытие

| Класс | Тестов | Что проверяется |
| --- | ---: | --- |
| [RegistrationTests](src/test/java/tests/RegistrationTests.java) | 3 | Создание пользователя, занятый логин и отсутствие логина |
| [LoginTests](src/test/java/tests/LoginTests.java) | 3 | Получение access- и refresh-токенов, неверный пароль и отсутствие пароля |
| [LogoutTests](src/test/java/tests/LogoutTests.java) | 2 | Отзыв refresh-токена и выход без токена |
| [UpdateUserTests](src/test/java/tests/UpdateUserTests.java) | 2 | Сохранение имени после PATCH и отказ при некорректном email |
| [ClubsTests](src/test/java/tests/ClubsTests.java) | 10 | Список и пагинация, обязательные поля, создание с авторизацией и без неё, чтение, PUT, PATCH и удаление |
| [ClubTests](src/test/java/tests/ClubTests.java) | 1 | Подготовка клуба через API, отказ при попытке владельца покинуть клуб через интерфейс и проверка членства через API |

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

### Подготовка и очистка данных

Перед каждым тестом [BaseTest](src/test/java/helpers/BaseTest.java) генерирует уникальный логин. API- и UI-тесты используют общий пароль `TEST_PASSWORD` из [TestData](src/test/java/helpers/TestData.java). [BaseUiTest](src/test/java/helpers/BaseUiTest.java) настраивает Selenide и подключает Allure. После UI-теста [Attach](src/test/java/helpers/Attach.java) сохраняет скриншот и исходный код страницы, а при удалённом запуске добавляет плеер со ссылкой на `/video/<sessionId>.mp4` на сервере Selenoid. Затем браузер закрывается.

[BaseApiTest](src/test/java/helpers/BaseApiTest.java) и `BaseUiTest` помечают сценарии тегами `api` и `ui`. Для обоих типов тестов `BaseTest` готовит данные через API по одному из тегов ниже.

| Тег | Действия перед тестом |
| --- | --- |
| Без тега подготовки | Автоматическая регистрация и вход пропускаются. |
| `@Tag(REGISTER)` | Метод `register()` создаёт пользователя и сохраняет `userId`. |
| `@Tag(LOGIN)` | После регистрации метод `login()` получает `accessToken` и `refreshToken`. |
| `@Tag(CREATE_CLUB)` | После регистрации и входа создаётся клуб `createdClub`. Метод `deletePreparedClub()` удаляет его после теста. |

В UI-тестах с `LOGIN` или `CREATE_CLUB` класс `BaseUiTest` записывает сессию в `localStorage` под ключом `book_club_auth`. В тесте сразу открывайте нужную страницу. Для `CREATE_CLUB` достаточно одного тега.

В API-сценариях со своими данными клуба используется `@Tag(LOGIN)`. Метод `data.randomClub()` подготавливает тело запроса, а `api.clubs.createClub()` отправляет его на сервер. Тест сравнивает `owner` с сохранённым `userId`.

Метод `createTestClub()` сохраняет ID каждого созданного клуба. После теста `@AfterEach` удаляет клубы по этим ID даже при падении проверки. В сценарии удаления тест сам удаляет клуб и исключает его ID из списка, чтобы избежать повторного DELETE.

## Устройство проекта

- [ApiClient](src/test/java/api/ApiClient.java) объединяет `api.auth`, `api.users` и `api.clubs`. Регистрация и обновление профиля используют `api.users`. Пути собраны в [Routes](src/test/java/api/Routes.java).
- [DataGenerator](src/test/java/helpers/DataGenerator.java) создаёт тестовые данные. UUID в логинах и названиях клубов позволяет запускать тесты на общем стенде. [TestData](src/test/java/helpers/TestData.java) хранит ожидаемые сообщения, префикс токенов и выражение для проверки IPv4.
- [Модели](src/test/java/models) описывают тела запросов и ответов. [Спецификации](src/test/java/specs) задают параметры REST Assured, ожидаемые HTTP-коды и проверки [JSON-схем](src/test/resources/schemas). Для запросов с токеном используется `authorizedRequest(accessToken)`.
- [Схема клуба](src/test/resources/schemas/clubs/club_response_schema.json) применяется к ответам POST, GET по ID, PUT и PATCH. Схема списка ссылается на неё через `$ref` для каждого элемента `results`.

## Отчёты и CI

После запуска откройте `build/reports/tests/test/index.html`. XML-результаты для Jenkins находятся в `build/test-results/test/`. Для запуска в Jenkins без графического окружения используйте JDK 17 и `./gradlew clean test -Dheadless=true`.

Для просмотра Allure установите Node.js и npm. После `./gradlew clean test` выполните из корня проекта

```bash
npm ci
npx allure generate build/allure-results --output allure-report --open --host 127.0.0.1
```

Результаты Allure и логи HTTP могут содержать пароли и токены тестовых пользователей. Перед публикацией удалите конфиденциальные данные из отчётов.
