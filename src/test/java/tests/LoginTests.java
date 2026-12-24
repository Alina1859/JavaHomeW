package tests;

import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static helpers.TestData.LOGIN_TOKEN_PREFIX;
import static helpers.TestData.LOGIN_WRONG_CREDENTIALS_ERROR;
import static helpers.TestData.TEST_PASSWORD;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Авторизация")
public class LoginTests extends BaseApiTest {

    @Test
    @Description("POST /auth/token/ с валидными учётными данными: "
            + "access и refresh начинаются с ожидаемого префикса и не совпадают друг с другом.")
    @DisplayName("[API] Успешная авторизация")
    @Severity(SeverityLevel.CRITICAL)
    @Tag(REGISTER)
    public void successfulLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, TEST_PASSWORD);

        SuccessfulLoginResponseModel loginResponse = api.auth.login(loginData);

        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();

        step("Проверяем префиксы токенов и различие между access и refresh", () -> {
            assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
            assertThat(actualAccess).isNotEqualTo(actualRefresh);
        });
    }

    @Test
    @Description("POST /auth/token/ с неверным паролем зарегистрированного пользователя "
            + "возвращает 401 и сообщение об ошибке в поле detail.")
    @DisplayName("[API] Отказ в авторизации при неверном пароле")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    public void wrongCredentialsLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, TEST_PASSWORD + "-wrong");

        WrongCredentialsLoginResponseModel loginResponse =
                api.auth.loginWrongCredentials(loginData);

        String expectedDetailError = LOGIN_WRONG_CREDENTIALS_ERROR;
        String actualDetailError = loginResponse.detail();

        step("Проверяем сообщение об ошибке при неверном пароле", () -> {
            assertThat(actualDetailError).isEqualTo(expectedDetailError);
        });
    }

    @Test
    @Description("POST /auth/token/ без поля password возвращает 400 и указывает, "
            + "что пароль обязателен.")
    @DisplayName("[API] Вход без пароля")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithoutPasswordTest() {
        api.auth.loginWithoutPassword(username);
    }
}
