# Book Club · API-тесты

20 интеграционных тестов на Java проверяют регистрацию, авторизацию, профиль пользователя и работу с книжными клубами. Контракт API описан в [Swagger](https://book-club.qa.guru/api/v1/docs/swagger/).

## Запуск

Нужны JDK 17 и доступ к учебному API. Gradle Wrapper при первом запуске скачает Gradle 9.6.0 и зависимости проекта. На Windows используйте `gradlew.bat` вместо `./gradlew`.

Запуск всего набора с очисткой предыдущих результатов

```bash
./gradlew clean test
```

Запуск всех тестов клубов или одного сценария

```bash
./gradlew test --tests tests.ClubsTests
./gradlew test --tests tests.ClubsTests.updateClubDescriptionTest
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

Перед каждым тестом [BaseTest](src/test/java/helpers/BaseTest.java) генерирует логин и пароль. Дальнейшие действия зависят от тега JUnit.

| Тег | Действия перед тестом |
| --- | --- |
| Без тега | Автоматическая регистрация и вход пропускаются. |
| `@Tag(REGISTER)` | Метод `register()` создаёт пользователя и сохраняет `userId`. |
| `@Tag(LOGIN)` | После регистрации метод `login()` получает `accessToken` и `refreshToken`. |

Каждый сценарий, которому нужен существующий клуб, создаёт его сам. Метод `data.randomClub()` подготавливает тело запроса, а `api.clubs.createClub()` отправляет его на сервер. Тест сравнивает `owner` с сохранённым `userId`.

Метод `createTestClub()` сохраняет ID каждого созданного клуба. После теста `@AfterEach` удаляет клубы по этим ID даже при падении проверки. В сценарии удаления тест сам удаляет клуб и исключает его ID из списка, чтобы избежать повторного DELETE.

## Устройство проекта

- [ApiClient](src/test/java/api/ApiClient.java) объединяет `api.auth`, `api.users` и `api.clubs`. Регистрация и обновление профиля используют `api.users`. Пути собраны в [Routes](src/test/java/api/Routes.java).
- [DataGenerator](src/test/java/helpers/DataGenerator.java) создаёт тестовые данные. UUID в логинах и названиях клубов позволяет запускать тесты на общем стенде. [TestData](src/test/java/helpers/TestData.java) хранит ожидаемые сообщения, префикс токенов и выражение для проверки IPv4.
- [Модели](src/test/java/models) описывают тела запросов и ответов. [Спецификации](src/test/java/specs) задают параметры REST Assured, ожидаемые HTTP-коды и проверки [JSON-схем](src/test/resources/schemas). Для запросов с токеном используется `authorizedRequest(accessToken)`.
- [Схема клуба](src/test/resources/schemas/clubs/club_response_schema.json) применяется к ответам POST, GET по ID, PUT и PATCH. Схема списка ссылается на неё через `$ref` для каждого элемента `results`.

## Отчёты и CI

После запуска откройте `build/reports/tests/test/index.html`. XML-результаты для Jenkins находятся в `build/test-results/test/`. Для запуска в Jenkins используйте Gradle Wrapper с задачами `clean test` и JDK 17.

Для просмотра Allure установите Node.js и npm. После `./gradlew clean test` выполните из корня проекта

```bash
npm ci
npx allure generate build/allure-results --output allure-report --open --host 127.0.0.1
```

Результаты Allure и логи HTTP могут содержать пароли и токены тестовых пользователей. Перед публикацией удалите конфиденциальные данные из отчётов.
