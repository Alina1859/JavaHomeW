package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.UpdateClubDescriptionBodyModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Клубы")
public class ClubsTests extends BaseTest {

    private final CreateClubBodyModel clubData = data.randomClub();
    private ClubModel club;

    @AfterEach
    void deleteTestClub() {
        if (club != null && club.id() != null) {
            api.clubs.deleteClub(accessToken, club.id());
        }
    }

    @Test
    @Description("POST /clubs/ с корректными данными без токена возвращает 401.")
    @DisplayName("[API] Создание клуба без авторизации")
    @Severity(SeverityLevel.NORMAL)
    public void createClubWithoutAuthTest() {
        api.clubs.createClubWithoutAuth(clubData);
    }

    @Test
    @Description("Публичный GET /clubs/ без авторизации возвращает неотрицательный count и список results.")
    @DisplayName("[API] GET /clubs/ — ответ не null, структура валидна")
    @Severity(SeverityLevel.CRITICAL)
    public void getClubsReturns200AndValidStructure() {
        ClubsListResponseModel response = api.clubs.getClubs();

        assertThat(response).isNotNull();
        assertThat(response.count()).isGreaterThanOrEqualTo(0);
        assertThat(response.results()).isNotNull();
    }

    @Test
    @Description("Если есть следующая страница, первая содержит только часть клубов. Иначе размер results равен count.")
    @DisplayName("[API] GET /clubs/ — размер первой страницы согласуется с count и next")
    @Severity(SeverityLevel.NORMAL)
    public void getClubsCountMatchesPagination() {
        ClubsListResponseModel response = api.clubs.getClubs();

        if (response.next() == null) {
            assertThat(response.results()).hasSize(response.count());
        } else {
            assertThat(response.results()).isNotEmpty().hasSizeLessThan(response.count());
        }
    }

    @Test
    @Description("Для каждого клуба проверяются id, данные книги, описание, ссылка на чат, владелец, участники, отзывы и дата создания.")
    @DisplayName("[API] GET /clubs/ — у каждого клуба заполнены обязательные поля")
    @Severity(SeverityLevel.NORMAL)
    public void getClubsEachClubHasRequiredFields() {
        ClubsListResponseModel response = api.clubs.getClubs();

        for (ClubModel club : response.results()) {
            assertThat(club.id()).isNotNull().isPositive();
            assertThat(club.bookTitle()).isNotNull();
            assertThat(club.bookAuthors()).isNotNull();
            assertThat(club.publicationYear()).isNotNull();
            assertThat(club.description()).isNotNull();
            assertThat(club.telegramChatLink()).isNotNull();
            assertThat(club.owner()).isNotNull().isPositive();
            assertThat(club.members()).isNotNull();
            assertThat(club.reviews()).isNotNull();
            assertThat(club.created()).isNotNull();
        }
    }

    @Test
    @Description("На первой странице previous равен null. Если есть следующая страница, ссылка next не пустая.")
    @DisplayName("[API] GET /clubs/ — поля пагинации присутствуют")
    @Severity(SeverityLevel.MINOR)
    public void getClubsPaginationFieldsPresent() {
        ClubsListResponseModel response = api.clubs.getClubs();

        assertThat(response.count()).isNotNull();
        assertThat(response.results()).isNotNull();
        assertThat(response.previous()).isNull();
        if (response.next() != null) {
            assertThat(response.next()).isNotBlank();
        }
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Создание клуба")
    @Description("POST /clubs/ возвращает 201, ID клуба, данные книги и ID создателя в поле owner.")
    public void createClubTest() {
        club = api.clubs.createClub(accessToken, clubData);
        assertThat(club.id()).isPositive();
        assertThat(club.owner()).isEqualTo(userId);
        assertThat(club.created()).isNotBlank();
        assertClubData(club, clubData);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Чтение клуба по ID без авторизации")
    @Description("GET /clubs/{id}/ возвращает созданный клуб с данными книги и владельцем.")
    public void getClubByIdTest() {
        club = api.clubs.createClub(accessToken, clubData);
        ClubModel response = api.clubs.getClub(club.id());

        assertThat(response.id()).isEqualTo(club.id());
        assertThat(response.owner()).isEqualTo(userId);
        assertClubData(response, clubData);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Полное обновление клуба")
    @Description("PUT /clubs/{id}/ заменяет все редактируемые поля. GET подтверждает сохранение изменений.")
    public void updateClubTest() {
        club = api.clubs.createClub(accessToken, clubData);
        CreateClubBodyModel updateData = data.updatedClub();

        ClubModel updated = api.clubs.updateClub(accessToken, club.id(), updateData);

        assertThat(updated.id()).isEqualTo(club.id());
        assertThat(updated.owner()).isEqualTo(userId);
        assertClubData(updated, updateData);
        assertClubData(api.clubs.getClub(club.id()), updateData);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Частичное обновление описания клуба")
    @Description("PATCH /clubs/{id}/ сохраняет новое описание без изменения данных книги, ссылки и владельца.")
    public void updateClubDescriptionTest() {
        club = api.clubs.createClub(accessToken, clubData);
        UpdateClubDescriptionBodyModel patch = new UpdateClubDescriptionBodyModel("Встречаемся по субботам");

        ClubModel updated = api.clubs.updateClubDescription(accessToken, club.id(), patch);

        assertThat(updated.id()).isEqualTo(club.id());
        assertThat(updated.description()).isEqualTo(patch.description());

        ClubModel saved = api.clubs.getClub(club.id());
        assertThat(saved.description()).isEqualTo(patch.description());
        assertThat(saved).usingRecursiveComparison()
                .ignoringFields("description", "modified")
                .isEqualTo(club);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Удаление клуба владельцем")
    @Description("DELETE /clubs/{id}/ возвращает 204 без тела. Повторный GET по тому же ID возвращает 404.")
    public void deleteClubTest() {
        club = api.clubs.createClub(accessToken, clubData);
        int id = club.id();

        api.clubs.deleteClub(accessToken, id);
        club = null;

        api.clubs.checkClubNotFound(id);
    }

    private void assertClubData(ClubModel actual, CreateClubBodyModel expected) {
        assertThat(actual.bookTitle()).isEqualTo(expected.bookTitle());
        assertThat(actual.bookAuthors()).isEqualTo(expected.bookAuthors());
        assertThat(actual.publicationYear()).isEqualTo(expected.publicationYear());
        assertThat(actual.description()).isEqualTo(expected.description());
        assertThat(actual.telegramChatLink()).isEqualTo(expected.telegramChatLink());
    }
}
