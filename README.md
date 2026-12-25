# owner-lib

Стартовый проект для автотестов на Java 21. Gradle Wrapper, JUnit 5, REST Assured, Selenide и Allure уже настроены.

Для проверки сборки выполните `./gradlew test`. Пока в проекте нет тестов, Gradle покажет `NO-SOURCE`.

- В `src/test/java/config` добавляйте классы конфигурации.
- В `src/test/resources` храните файлы настроек и схемы.
- В `src/test/java/tests` размещайте API- и UI-тесты.
