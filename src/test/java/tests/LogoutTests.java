package tests;

import helpers.BaseTest;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.missingFieldResponseSpec;
import static specs.logout.LogoutSpec.revokedRefreshTokenResponseSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;

public class LogoutTests extends BaseTest {

    @Test
    @DisplayName("После выхода refresh-токен больше не позволяет обновить сессию")
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void successfulLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        given(baseRequestSpec)
                .body(logoutData)
                .when()
                .post("auth/logout/")
                .then()
                .spec(successfulLogoutResponseSpec);

        given(baseRequestSpec)
                .body(logoutData)
                .when()
                .post("auth/token/refresh/")
                .then()
                .spec(revokedRefreshTokenResponseSpec);
    }

    @Test
    @DisplayName("При выходе без токена API указывает на обязательное поле refresh")
    public void logoutWithoutRefreshTokenTest() {
        given(baseRequestSpec)
                .body(Map.of())
                .when()
                .post("auth/logout/")
                .then()
                .spec(missingFieldResponseSpec("refresh"));
    }
}
