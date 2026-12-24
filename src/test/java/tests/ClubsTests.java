package tests;

import api.Routes;
import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.UpdateClubDescriptionBodyModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Клубы")
public class ClubsTests extends BaseApiTest {

    private final CreateClubBodyModel clubData = data.randomClub();
    private final List<Integer> clubIds = new ArrayList<>();

    private ClubModel createTestClub(CreateClubBodyModel body) {
        ClubModel club = api.clubs.createClub(accessToken, body);
        clubIds.add(club.id());
        return club;
    }

    @AfterEach
    void deleteTestClubs() {
        clubIds.forEach(id -> api.clubs.deleteClub(accessToken, id));
    }

    @Test
    @Description("POST /clubs/ с корректными данными без токена возвращает 401.")
    @DisplayName("[API] Создание клуба без авторизации")
    @Severity(SeverityLevel.NORMAL)
    public void createClubWithoutAuthTest() {
        api.clubs.createClubWithoutAuth(clubData);
    }

    @Test
    @Description("Публичный GET /clubs/ без авторизации возвращает неотрицательный count "
            + "и список results.")
    @DisplayName("[API] GET /clubs/ — ответ не null, структура валидна")
    @Severity(SeverityLevel.CRITICAL)
    public void getClubsReturns200AndValidStructure() {
        ClubsListResponseModel response = api.clubs.getClubs();

        step("Проверяем структуру списка клубов и неотрицательное количество записей", () -> {
            assertThat(response).isNotNull();
            assertThat(response.count()).isGreaterThanOrEqualTo(0);
            assertThat(response.results()).isNotNull();
        });
    }

    @Test
    @Tag(LOGIN)
    @Description("Поиск по уникальной метке возвращает один созданный клуб без ссылок на "
            + "соседние страницы.")
    @DisplayName("[API] GET /clubs/ — единственная страница содержит все найденные клубы")
    @Severity(SeverityLevel.NORMAL)
    public void getClubsCountMatchesPagination() {
        String search = UUID.randomUUID().toString();
        ClubModel club = createTestClub(data.randomClub("Книга " + search));

        ClubsListResponseModel response = api.clubs.searchClubs(search, 1, 1);

        step("Проверяем, что поиск вернул только созданный клуб", () -> {
            assertThat(response.count()).isEqualTo(1);
            assertThat(response.results()).extracting(ClubModel::id).containsExactly(club.id());
        });

        step("Проверяем отсутствие ссылок на соседние страницы", () -> {
            assertThat(response.previous()).isNull();
            assertThat(response.next()).isNull();
        });
    }

    @Test
    @Tag(LOGIN)
    @Description("Поиск по уникальной метке возвращает созданный клуб с данными книги, "
            + "владельцем, участниками, отзывами и датой создания.")
    @DisplayName("[API] GET /clubs/ — обязательные поля созданного клуба в результатах поиска")
    @Severity(SeverityLevel.NORMAL)
    public void getClubsEachClubHasRequiredFields() {
        String search = UUID.randomUUID().toString();
        CreateClubBodyModel expected = data.randomClub("Книга " + search);
        ClubModel created = createTestClub(expected);

        ClubsListResponseModel response = api.clubs.searchClubs(search, 1, 1);

        step("Проверяем, что найден ровно один клуб", () -> {
            assertThat(response.count()).isEqualTo(1);
            assertThat(response.results()).hasSize(1);
        });
        ClubModel club = response.results().get(0);

        step("Проверяем обязательные поля и владельца найденного клуба", () -> {
            assertThat(club.id()).isPositive().isEqualTo(created.id());
            assertClubData(club, expected);
            assertThat(club.owner()).isPositive().isEqualTo(userId);
            assertThat(club.members()).isNotNull();
            assertThat(club.reviews()).isNotNull();
            assertThat(club.created()).isNotBlank();
        });
    }

    @Test
    @Tag(LOGIN)
    @Description("Два клуба с общей меткой и размером страницы 1 дают две страницы с "
            + "взаимными ссылками.")
    @DisplayName("[API] GET /clubs/ — переход между первой и последней страницами")
    @Severity(SeverityLevel.NORMAL)
    public void getClubsPaginationFieldsPresent() {
        String search = UUID.randomUUID().toString();
        ClubModel firstClub = createTestClub(data.randomClub("Том 1 " + search));
        ClubModel secondClub = createTestClub(data.randomClub("Том 2 " + search));

        ClubsListResponseModel first = api.clubs.searchClubs(search, 1, 1);
        ClubsListResponseModel last = api.clubs.searchClubs(search, 2, 1);

        step("Проверяем размер первой страницы и ссылку на вторую", () -> {
            assertThat(first.count()).isEqualTo(2);
            assertThat(first.results()).hasSize(1);
            assertThat(first.previous()).isNull();
            assertThat(first.next()).isNotBlank();
            URI next = URI.create(first.next());
            assertThat(next.getPath()).isEqualTo(RestAssured.basePath + Routes.CLUBS);
            assertThat(next.getQuery().split("&"))
                    .containsExactlyInAnyOrder("page=2", "page_size=1", "search=" + search);
        });

        step("Проверяем размер последней страницы и ссылку на первую", () -> {
            assertThat(last.count()).isEqualTo(2);
            assertThat(last.results()).hasSize(1);
            assertThat(last.previous()).isNotBlank();
            URI previous = URI.create(last.previous());
            assertThat(previous.getPath()).isEqualTo(RestAssured.basePath + Routes.CLUBS);
            assertThat(previous.getQuery().split("&"))
                    .containsExactlyInAnyOrder("page_size=1", "search=" + search);
            assertThat(last.next()).isNull();
        });

        step("Проверяем, что оба клуба встречаются по одному разу", () -> {
            assertThat(List.of(first.results().get(0).id(), last.results().get(0).id()))
                    .containsExactlyInAnyOrder(firstClub.id(), secondClub.id());
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Создание клуба")
    @Description("POST /clubs/ возвращает 201, ID клуба, данные книги и ID создателя в поле owner.")
    public void createClubTest() {
        ClubModel club = createTestClub(clubData);

        step("Проверяем ID, владельца и дату создания клуба", () -> {
            assertThat(club.id()).isPositive();
            assertThat(club.owner()).isEqualTo(userId);
            assertThat(club.created()).isNotBlank();
        });

        step("Проверяем данные книги, описание и ссылку на чат", () -> {
            assertClubData(club, clubData);
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Чтение клуба по ID без авторизации")
    @Description("GET /clubs/{id}/ возвращает созданный клуб с данными книги и владельцем.")
    public void getClubByIdTest() {
        ClubModel club = createTestClub(clubData);
        ClubModel response = api.clubs.getClub(club.id());

        step("Проверяем ID и владельца полученного клуба", () -> {
            assertThat(response.id()).isEqualTo(club.id());
            assertThat(response.owner()).isEqualTo(userId);
        });

        step("Проверяем данные книги, описание и ссылку на чат", () -> {
            assertClubData(response, clubData);
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Полное обновление клуба")
    @Description("PUT /clubs/{id}/ заменяет все редактируемые поля. "
            + "GET подтверждает сохранение изменений.")
    public void updateClubTest() {
        ClubModel club = createTestClub(clubData);
        CreateClubBodyModel updateData = data.updatedClub();

        ClubModel updated = api.clubs.updateClub(accessToken, club.id(), updateData);

        step("Проверяем, что ID и владелец клуба остались прежними", () -> {
            assertThat(updated.id()).isEqualTo(club.id());
            assertThat(updated.owner()).isEqualTo(userId);
        });

        step("Проверяем обновлённые данные клуба в ответе на PUT", () -> {
            assertClubData(updated, updateData);
        });

        ClubModel saved = api.clubs.getClub(club.id());

        step("Проверяем, что GET возвращает сохранённые изменения", () -> {
            assertClubData(saved, updateData);
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Частичное обновление описания клуба")
    @Description("PATCH /clubs/{id}/ сохраняет новое описание без изменения данных книги, "
            + "ссылки и владельца.")
    public void updateClubDescriptionTest() {
        ClubModel club = createTestClub(clubData);
        UpdateClubDescriptionBodyModel patch =
                new UpdateClubDescriptionBodyModel("Встречаемся по субботам");

        ClubModel updated = api.clubs.updateClubDescription(accessToken, club.id(), patch);

        step("Проверяем ID и новое описание клуба в ответе на PATCH", () -> {
            assertThat(updated.id()).isEqualTo(club.id());
            assertThat(updated.description()).isEqualTo(patch.description());
        });

        ClubModel saved = api.clubs.getClub(club.id());

        step("Проверяем, что описание сохранилось, а остальные данные клуба не изменились", () -> {
            assertThat(saved.description()).isEqualTo(patch.description());
            assertThat(saved).usingRecursiveComparison()
                    .ignoringFields("description", "modified")
                    .isEqualTo(club);
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    @DisplayName("[API] Удаление клуба владельцем")
    @Description("DELETE /clubs/{id}/ возвращает 204 без тела. "
            + "Повторный GET по тому же ID возвращает 404.")
    public void deleteClubTest() {
        ClubModel club = createTestClub(clubData);
        int id = club.id();

        api.clubs.deleteClub(accessToken, id);
        clubIds.remove(Integer.valueOf(id));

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
