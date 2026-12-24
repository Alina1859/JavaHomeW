package api;

import io.qameta.allure.Step;
import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.UpdateClubDescriptionBodyModel;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.authorizedRequest;
import static specs.BaseSpec.baseRequestSpec;
import static specs.clubs.ClubsSpec.clubNotFoundResponseSpec;
import static specs.clubs.ClubsSpec.noContentResponseSpec;
import static specs.clubs.ClubsSpec.successfulClubResponseSpec;
import static specs.clubs.ClubsSpec.successfulClubsListResponseSpec;
import static specs.clubs.ClubsSpec.successfulCreateClubResponseSpec;
import static specs.clubs.ClubsSpec.unauthorizedCreateClubResponseSpec;

public class ClubsApiClient {

    @Step("[API] Получение списка клубов GET " + Routes.CLUBS)
    public ClubsListResponseModel getClubs() {
        return given(baseRequestSpec)
                .when()
                .get(Routes.CLUBS)
                .then()
                .spec(successfulClubsListResponseSpec)
                .extract()
                .as(ClubsListResponseModel.class);
    }

    @Step("[API] Поиск клубов по запросу {search}, страница {page}, размер {pageSize}")
    public ClubsListResponseModel searchClubs(String search, int page, int pageSize) {
        return given(baseRequestSpec)
                .queryParam("search", search)
                .queryParam("page", page)
                .queryParam("page_size", pageSize)
                .when()
                .get(Routes.CLUBS)
                .then()
                .spec(successfulClubsListResponseSpec)
                .extract()
                .as(ClubsListResponseModel.class);
    }

    @Step("[API] Создание клуба POST " + Routes.CLUBS)
    public ClubModel createClub(String accessToken, CreateClubBodyModel body) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .post(Routes.CLUBS)
                .then()
                .spec(successfulCreateClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Попытка создать клуб без авторизации POST " + Routes.CLUBS)
    public void createClubWithoutAuth(CreateClubBodyModel body) {
        given(baseRequestSpec)
                .body(body)
                .when()
                .post(Routes.CLUBS)
                .then()
                .spec(unauthorizedCreateClubResponseSpec);
    }

    @Step("[API] Получить клуб по ID {id}")
    public ClubModel getClub(int id) {
        return given(baseRequestSpec)
                .when()
                .get(Routes.CLUB_BY_ID, id)
                .then()
                .spec(successfulClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Полностью обновить клуб {id}")
    public ClubModel updateClub(String accessToken, int id, CreateClubBodyModel body) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .put(Routes.CLUB_BY_ID, id)
                .then()
                .spec(successfulClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Изменить описание клуба {id}")
    public ClubModel updateClubDescription(
            String accessToken,
            int id,
            UpdateClubDescriptionBodyModel body
    ) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .patch(Routes.CLUB_BY_ID, id)
                .then()
                .spec(successfulClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Вступить в клуб {id}")
    public void joinClub(String accessToken, int id) {
        authorizedRequest(accessToken)
                .when()
                .post(Routes.CLUB_MEMBERSHIP, id)
                .then()
                .spec(noContentResponseSpec);
    }

    @Step("[API] Удалить клуб {id}")
    public void deleteClub(String accessToken, int id) {
        authorizedRequest(accessToken)
                .when()
                .delete(Routes.CLUB_BY_ID, id)
                .then()
                .spec(noContentResponseSpec);
    }

    @Step("[API] Проверить, что клуб {id} больше не доступен (404)")
    public void checkClubNotFound(int id) {
        given(baseRequestSpec)
                .when()
                .get(Routes.CLUB_BY_ID, id)
                .then()
                .spec(clubNotFoundResponseSpec);
    }
}
