package api;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationErrorResponseModel;
import models.registration.SuccessfulRegistrationResponseModel;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.registration.RegistrationSpec.existingUserResponseSpec;
import static specs.registration.RegistrationSpec.missingUsernameResponseSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;

public class RegistrationApiClient {

    @Step("[API] Зарегистрировать пользователя и получить профиль (201)")
    public SuccessfulRegistrationResponseModel register(RegistrationBodyModel registrationBody) {
        return postRegistration(registrationBody)
                .spec(successfulRegistrationResponseSpec)
                .extract().as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("[API] Зарегистрировать пользователя с занятым именем (400)")
    public RegistrationErrorResponseModel registerExistingUser(RegistrationBodyModel registrationBody) {
        return postRegistration(registrationBody)
                .spec(existingUserResponseSpec)
                .extract().as(RegistrationErrorResponseModel.class);
    }

    @Step("[API] Отправить запрос на регистрацию без имени пользователя (400)")
    public RegistrationErrorResponseModel registerWithoutUsername(String password) {
        return postRegistration(Map.of("password", password))
                .spec(missingUsernameResponseSpec)
                .extract().as(RegistrationErrorResponseModel.class);
    }

    private ValidatableResponse postRegistration(Object body) {
        return given(baseRequestSpec)
                .body(body)
                .when()
                .post("users/register/")
                .then();
    }
}
