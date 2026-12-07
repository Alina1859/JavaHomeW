# JavaHomeW — API-тесты Book Club

Автоматические API-тесты для сервиса [book-club.qa.guru](https://book-club.qa.guru/api/v1/docs/swagger/): регистрация пользователей и вход по логину и паролю.

## Стек

- Java 17+
- Gradle 9 (wrapper)
- JUnit 5 — запуск тестов
- RestAssured 6.3.0 — HTTP-запросы и проверки ответов
- json-schema-validator 6.3.0 — проверка ответа по JSON-схеме
- Hamcrest 3.0 и AssertJ 3.27.7 — проверки значений
- Datafaker 2.7.0 — генерация тестовых данных
- Jackson 3.1.0 — сериализация моделей в JSON
- Allure — отчёты

## Структура

```
src/test/java
├── helpers
│   ├── BaseTest.java      базовый класс: baseURI = https://book-club.qa.guru, случайные username и password перед каждым тестом
│   └── DataTest.java      тестовые константы (логин, неверный пароль, тексты ошибок, префикс токена, регулярка IP)
├── models
│   ├── clubs
│   │   ├── ClubModel.java              клуб
│   │   ├── ClubReviewModel.java        отзыв на клуб
│   │   ├── ClubReviewUserModel.java    автор отзыва
│   │   └── ClubsListResponseModel.java пагинированный список клубов
│   ├── login
│   │   ├── LoginBodyModel.java                  тело запроса входа
│   │   ├── LoginResponseModel.java              ответ входа: access, refresh
│   │   └── WrongCredentialsLoginResponseModel.java ответ на неверные данные: detail
│   ├── logout
│   │   └── LogoutBodyModel.java        тело запроса выхода: refresh
│   └── registration
│       ├── RegistrationBodyModel.java           тело запроса регистрации
│       ├── SuccessfulRegistrationResponseModel.java ответ регистрации (201)
│       └── ExistingUserResponseModel.java       ответ на повторную регистрацию (400)
├── tests
│   ├── RegistrationTests.java   регистрация и повторная регистрация
│   └── LoginTests.java          вход и неверные данные для входа
src/test/resources/schemas
├── clubs/clubs_list_response_schema.json
├── login
│   ├── successful_login_response_schema.json
│   └── wrong_credentials_login_response_schema.json
└── registration
    ├── successful_registration_response_schema.json
    └── existing_user_registration_response_schema.json
```

Путь `/api/v1` задаётся в каждом запросе через `.basePath("/api/v1")`, а `BaseTest` задаёт только хост.

## Тесты

- `RegistrationTests.successfulRegistrationTest` — регистрирует пользователя со случайными данными, ожидает 201, проверяет схему ответа и поля `id`, `username`, `firstName`, `lastName`, `email`, `remoteAddr`.
- `RegistrationTests.existingUserWrongRegistrationTest` — регистрирует пользователя дважды, второй раз ожидает 400, проверяет схему ответа и сообщение о том, что пользователь уже существует.
- `LoginTests.successfulLoginTest` — регистрирует пользователя, входит с его логином и паролем, проверяет схему ответа и формат токенов `access` и `refresh`.
- `LoginTests.wrongCredentialsLoginTest` — входит с неверным паролем, ожидает 401, проверяет схему ответа и сообщение `Invalid username or password.`.

## Запуск

Все тесты:

```
./gradlew clean test
```

Один класс:

```
./gradlew test --tests tests.RegistrationTests
```

Тесты ходят в реальный сервис. Каждый запуск `RegistrationTests` создаёт нового пользователя на `book-club.qa.guru`.

## Запуск в Jenkins

Job запускает `clean test` через Invoke Gradle. Тесты API не используют Selenoid, поэтому параметры Selenoid для них не нужны.

Тестовые логин и пароль из `DataTest` лежат в репозитории. Если понадобится отдельный тестовый пользователь, его лучше передавать через параметры сборки или переменные окружения.
