package api;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import models.logout.LogoutBodyModel;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.missingFieldResponseSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.login.LoginSpec.wrongCredentialsLoginResponseSpec;
import static specs.logout.LogoutSpec.revokedRefreshTokenResponseSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;

public class AuthApiClient {

    @Step("[API] Войти с верным паролем и получить токены (200)")
    public SuccessfulLoginResponseModel login(LoginBodyModel loginBody) {
        return post("auth/token/", loginBody)
                .spec(successfulLoginResponseSpec)
                .extract().as(SuccessfulLoginResponseModel.class);
    }

    public String loginAndGetRefreshToken(LoginBodyModel loginBody) {
        return login(loginBody).refresh();
    }

    @Step("[API] Войти с неверным паролем и проверить ошибку авторизации (401)")
    public WrongCredentialsLoginResponseModel loginWrongCredentials(LoginBodyModel loginBody) {
        return post("auth/token/", loginBody)
                .spec(wrongCredentialsLoginResponseSpec)
                .extract().as(WrongCredentialsLoginResponseModel.class);
    }

    @Step("[API] Войти без пароля и проверить ошибку поля password (400)")
    public void loginWithoutPassword(String username) {
        post("auth/token/", Map.of("username", username))
                .spec(missingFieldResponseSpec("password"));
    }

    @Step("[API] Выйти с действующим refresh-токеном (200)")
    public void logout(LogoutBodyModel logoutBody) {
        post("auth/logout/", logoutBody)
                .spec(successfulLogoutResponseSpec);
    }

    @Step("[API] Попробовать обновить сессию с отозванным токеном (401)")
    public void refreshWithRevokedToken(LogoutBodyModel logoutBody) {
        post("auth/token/refresh/", logoutBody)
                .spec(revokedRefreshTokenResponseSpec);
    }

    @Step("[API] Выйти без токена и проверить ошибку поля refresh (400)")
    public void logoutWithoutRefreshToken() {
        post("auth/logout/", Map.of())
                .spec(missingFieldResponseSpec("refresh"));
    }

    private ValidatableResponse post(String path, Object body) {
        return given(baseRequestSpec)
                .body(body)
                .when()
                .post(path)
                .then();
    }
}
