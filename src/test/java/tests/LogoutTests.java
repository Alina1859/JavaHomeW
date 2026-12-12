package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.missingFieldResponseSpec;
import static specs.logout.LogoutSpec.revokedRefreshTokenResponseSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;

@Feature("Выход из аккаунта")
public class LogoutTests extends BaseTest {

    @Test
    @Description("POST /auth/logout/ возвращает 200. Попытка обновить сессию через POST /auth/token/refresh/ с тем же токеном возвращает 401.")
    @DisplayName("[API] Выход и отзыв refresh-токена")
    @Severity(SeverityLevel.CRITICAL)
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void successfulLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        step("Выйти с действующим refresh-токеном (200)", () -> {
            given(baseRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("auth/logout/")
                    .then()
                    .spec(successfulLogoutResponseSpec);
        });

        step("Попробовать обновить сессию с отозванным токеном (401)", () -> {
            given(baseRequestSpec)
                    .body(logoutData)
                    .when()
                    .post("auth/token/refresh/")
                    .then()
                    .spec(revokedRefreshTokenResponseSpec);
        });
    }

    @Test
    @Description("POST /auth/logout/ без поля refresh возвращает 400 и указывает, что токен обязателен.")
    @DisplayName("[API] Выход без refresh-токена")
    @Severity(SeverityLevel.NORMAL)
    public void logoutWithoutRefreshTokenTest() {
        step("Выйти без токена и проверить ошибку поля refresh (400)", () -> {
            given(baseRequestSpec)
                    .body(Map.of())
                    .when()
                    .post("auth/logout/")
                    .then()
                    .spec(missingFieldResponseSpec("refresh"));
        });
    }
}
