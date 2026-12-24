package api;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationErrorResponseModel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.user.InvalidEmailResponseModel;
import models.user.UpdateEmailBodyModel;
import models.user.UpdateFirstNameBodyModel;
import models.user.UserProfileResponseModel;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.authorizedRequest;
import static specs.BaseSpec.baseRequestSpec;
import static specs.registration.RegistrationSpec.existingUserResponseSpec;
import static specs.registration.RegistrationSpec.missingUsernameResponseSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;
import static specs.user.UpdateUserSpec.invalidEmailResponseSpec;
import static specs.user.UpdateUserSpec.profileResponseSpec;

public class UsersApiClient {

    @Step("[API] Зарегистрировать пользователя и получить профиль (201)")
    public SuccessfulRegistrationResponseModel register(RegistrationBodyModel registrationBody) {
        return postRegistration(registrationBody)
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("[API] Зарегистрировать пользователя с занятым именем (400)")
    public RegistrationErrorResponseModel registerExistingUser(
            RegistrationBodyModel registrationBody
    ) {
        return postRegistration(registrationBody)
                .spec(existingUserResponseSpec)
                .extract()
                .as(RegistrationErrorResponseModel.class);
    }

    @Step("[API] Отправить запрос на регистрацию без имени пользователя (400)")
    public RegistrationErrorResponseModel registerWithoutUsername(String password) {
        return postRegistration(Map.of("password", password))
                .spec(missingUsernameResponseSpec)
                .extract()
                .as(RegistrationErrorResponseModel.class);
    }

    @Step("[API] Обновить имя пользователя (200)")
    public UserProfileResponseModel updateFirstName(
            String accessToken,
            UpdateFirstNameBodyModel updateBody
    ) {
        return patchProfile(accessToken, updateBody)
                .spec(profileResponseSpec)
                .extract()
                .as(UserProfileResponseModel.class);
    }

    @Step("[API] Получить профиль пользователя (200)")
    public UserProfileResponseModel getProfile(String accessToken) {
        return authorizedRequest(accessToken)
                .when()
                .get(Routes.PROFILE)
                .then()
                .spec(profileResponseSpec)
                .extract()
                .as(UserProfileResponseModel.class);
    }

    @Step("[API] Отправить некорректный email при обновлении профиля (400)")
    public InvalidEmailResponseModel updateWithInvalidEmail(
            String accessToken,
            UpdateEmailBodyModel updateBody
    ) {
        return patchProfile(accessToken, updateBody)
                .spec(invalidEmailResponseSpec)
                .extract()
                .as(InvalidEmailResponseModel.class);
    }

    private ValidatableResponse postRegistration(Object body) {
        return given(baseRequestSpec)
                .body(body)
                .when()
                .post(Routes.REGISTER)
                .then();
    }

    private ValidatableResponse patchProfile(String accessToken, Object body) {
        return authorizedRequest(accessToken)
                .body(body)
                .when()
                .patch(Routes.PROFILE)
                .then();
    }
}
