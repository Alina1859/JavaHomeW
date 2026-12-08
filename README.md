# Book Club · API-тесты

Автотесты на Java для учебного сервиса Book Club. Десять сценариев проверяют регистрацию, вход, выход и обновление профиля пользователя. [Swagger API](https://book-club.qa.guru/api/v1/docs/swagger/)

## Быстрый старт

Из корня проекта запустите весь набор через Gradle Wrapper. Для запуска нужен доступ к учебному API. Сценарии регистрации создают пользователей на стенде.

```bash
./gradlew clean test
```

Чтобы запустить один сценарий, укажите класс и метод. Например, так можно проверить выход пользователя:

```bash
./gradlew test --tests tests.LogoutTests.successfulLogoutTest
```

После запуска откройте `build/reports/tests/test/index.html`, чтобы посмотреть результат каждого теста.

## Что проверяется

Все пути в таблице указаны относительно `/api/v1/`.

| Сценарий | Метод и путь | Что проверяет тест |
| --- | --- | --- |
| Регистрация | `POST users/register/` | `201`, JSON-схему и данные созданного пользователя |
| Повторная регистрация | `POST users/register/` | `400` и сообщение о занятом имени |
| Регистрация без имени пользователя | `POST users/register/` | `400` и ошибку обязательного поля `username` |
| Вход | `POST auth/token/` | `200`, схему ответа и два разных токена — `access` и `refresh` |
| Неверный пароль | `POST auth/token/` | `401` и текст ошибки в поле `detail` |
| Вход без пароля | `POST auth/token/` | `400` и ошибку обязательного поля `password` |
| Выход | `POST auth/logout/`, затем `POST auth/token/refresh/` | `200` при выходе и `401` при попытке использовать отозванный токен |
| Выход без refresh-токена | `POST auth/logout/` | `400` и ошибку обязательного поля `refresh` |
| Изменение имени | `PATCH users/me/`, затем `GET users/me/` | Оба запроса возвращают `200`, а профиль содержит новое имя |
| Обновление с некорректным email | `PATCH users/me/` | `400` и сообщение об ошибке в поле `email` |

## Как устроены тесты

В [BaseTest](src/test/java/helpers/BaseTest.java) метод с `@BeforeEach` генерирует логин, пароль, имя и email перед каждым тестом. Теги JUnit определяют дополнительные шаги подготовки:

- **`@Tag(REGISTER)`** регистрирует пользователя. В [LoginTests](src/test/java/tests/LoginTests.java) этого достаточно, чтобы проверить сам вход.
- **`@Tag(REGISTER)` и `@Tag(LOGIN)`** сначала регистрируют пользователя, затем выполняют вход и сохраняют оба токена. [LogoutTests](src/test/java/tests/LogoutTests.java) использует refresh-токен для выхода, а [UpdateUserTests](src/test/java/tests/UpdateUserTests.java) передаёт access-токен при работе с профилем.

| Где искать | Что внутри |
| --- | --- |
| [Тесты](src/test/java/tests) | Сценарии и проверки результата |
| [Спецификации REST Assured](src/test/java/specs) | Настройки запросов и общие проверки ответов |
| [Модели](src/test/java/models) | Java-модели для отправки и чтения JSON |
| [JSON-схемы](src/test/resources/schemas) | Ожидаемая структура ответов API |

## Запросы, ответы и логи

Каждый запрос использует `given(baseRequestSpec)`. Эта спецификация задаёт формат JSON, базовый путь `/api/v1` и вывод запроса в консоль. После `.then()` тест подключает спецификацию ответа через `.spec(...)`. В логе видны HTTP-статус, заголовки и тело ответа, в том числе при регистрации и входе перед тестом.

Для пропущенного обязательного поля используется общая проверка `missingFieldResponseSpec(field)`. Например, тест входа без пароля передаёт `"password"` и ожидает статус `400` с сообщением `This field is required.` в поле `password`. Ту же проверку используют регистрация без `username` и выход без `refresh`. [BaseSpec.java](src/test/java/specs/BaseSpec.java)

## Инструменты и CI

Тесты запускает JUnit 5. REST Assured отправляет запросы, Jackson преобразует модели в JSON, Hamcrest и AssertJ проверяют ответы. Datafaker генерирует тестовые данные, Allure собирает результаты. Версии зависимостей указаны в [build.gradle](build.gradle).

В Jenkins для шага **Invoke Gradle** используется задача `clean test`.
