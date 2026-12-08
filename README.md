# Herokuapp · API-тест счетов

Один тест на Java проверяет, что по каждому `account_id` из списка счетов API возвращает именно запрошенный счёт. Идентификаторы для запросов тест берёт из ответа сервера. [ApiTests.java](src/test/java/tests/ApiTests.java)

## Сценарий

| Шаг | Запрос | Что проверяется |
| --- | --- | --- |
| Получить список | `GET /apitest/accounts` | Статус `200` и непустой JSON-массив. У каждого элемента есть строковый `account_id`, содержащий хотя бы один непробельный символ. |
| Открыть каждый счёт | `GET /apitest/accounts/{id}` | Статус `200` и JSON-объект счёта. Значение `account_id` в теле ответа совпадает с ID, переданным в пути. |

REST Assured проверяет JSON-схему до десериализации. Jackson читает список в `AccountData[]`, а отдельный счёт — в `AccountData`. Модель сопоставляет JSON-поле `account_id` с Java-полем `accountId` и допускает дополнительные поля в ответе. [Схема списка](src/test/resources/schemas/accounts-list.json) · [Схема счёта](src/test/resources/schemas/account.json) · [Модель](src/test/java/models/AccountData.java)

## Запуск

Из корня проекта запустите тест с установленным Gradle 9.6.0:

```bash
gradle test --tests tests.ApiTests
```

Тест обращается к `http://kn-ktapp.herokuapp.com`. При проверке 8 декабря 2026 года запрос списка вернул `404 Not Found` и HTML. В этом случае тест останавливается на первом запросе.

## Результаты

В консоли REST Assured печатает запросы и ответы, поэтому при падении видно, какой счёт проверялся и что вернул сервер. После запуска откройте HTML-отчёт JUnit-тестов в `build/reports/tests/test/index.html`.

После десериализации AssertJ проверяет список через `isNotEmpty()`, а каждый `account_id` — через `isNotBlank()`. Для отдельного счёта `isEqualTo(...)` дополнительно сверяет полученный идентификатор с запрошенным.

Перед тестом базовый URL задаётся в [BaseTest.java](src/test/java/helpers/BaseTest.java). Путь к счетам, логирование и проверки статуса и схемы собраны в [AccountsSpec.java](src/test/java/specs/AccountsSpec.java).
