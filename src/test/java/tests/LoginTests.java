package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.login.LoginBodyModel;
import models.login.LoginResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static helpers.DataTest.LOGIN_TOKEN_PREFIX;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.missingFieldResponseSpec;
import static specs.login.LoginSpec.*;

@Feature("Авторизация")
public class LoginTests extends BaseTest {

    @Test
    @Description("POST /auth/token/ с валидными учётными данными: access и refresh начинаются с ожидаемого префикса и не совпадают друг с другом.")
    @DisplayName("[API] Успешная авторизация")
    @Severity(SeverityLevel.CRITICAL)
    @Tag(REGISTER)
    public void successfulLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        LoginResponseModel loginResponse = step(
                "Войти с верным паролем и получить токены (200)",
                () -> given(baseRequestSpec)
                        .body(loginData)
                        .when()
                        .post("auth/token/")
                        .then()
                        .spec(successfulLoginResponseSpec)
                        .extract().as(LoginResponseModel.class));

        step("Проверить префиксы и различие токенов", () -> {
            String actualAccess = loginResponse.access();
            String actualRefresh = loginResponse.refresh();

            assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualAccess).isNotEqualTo(actualRefresh);
        });
    }

    @Test
    @Description("POST /auth/token/ с неверным паролем зарегистрированного пользователя возвращает 401 и сообщение об ошибке в поле detail.")
    @DisplayName("[API] Вход с неверным паролем")
    @Severity(SeverityLevel.CRITICAL)
    @Tag(REGISTER)
    public void wrongCredentialsLoginTest() {
        step("Отправить неверный пароль и проверить ошибку авторизации (401)", () -> {
            LoginBodyModel loginData = new LoginBodyModel(username, password + "-wrong");

            given(baseRequestSpec)
                    .body(loginData)
                    .when()
                    .post("auth/token/")
                    .then()
                    .spec(wrongCredentialsLoginResponseSpec);
        });
    }

    @Test
    @Description("POST /auth/token/ без поля password возвращает 400 и указывает, что пароль обязателен.")
    @DisplayName("[API] Вход без пароля")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithoutPasswordTest() {
        step("Войти без пароля и проверить ошибку поля password (400)", () -> {
            given(baseRequestSpec)
                    .body(Map.of("username", username))
                    .when()
                    .post("auth/token/")
                    .then()
                    .spec(missingFieldResponseSpec("password"));
        });
    }
}
