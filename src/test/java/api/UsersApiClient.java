package api;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import models.user.InvalidEmailResponseModel;
import models.user.UpdateEmailBodyModel;
import models.user.UpdateFirstNameBodyModel;
import models.user.UserProfileResponseModel;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.user.UpdateUserSpec.invalidEmailResponseSpec;
import static specs.user.UpdateUserSpec.profileResponseSpec;

public class UsersApiClient {

    @Step("[API] Обновить имя пользователя (200)")
    public UserProfileResponseModel updateFirstName(String accessToken, UpdateFirstNameBodyModel updateBody) {
        return patchProfile(accessToken, updateBody)
                .spec(profileResponseSpec)
                .extract().as(UserProfileResponseModel.class);
    }

    @Step("[API] Получить профиль пользователя (200)")
    public UserProfileResponseModel getProfile(String accessToken) {
        return given(baseRequestSpec)
                .auth().oauth2(accessToken)
                .when()
                .get("users/me/")
                .then()
                .spec(profileResponseSpec)
                .extract().as(UserProfileResponseModel.class);
    }

    @Step("[API] Отправить некорректный email при обновлении профиля (400)")
    public InvalidEmailResponseModel updateWithInvalidEmail(String accessToken, UpdateEmailBodyModel updateBody) {
        return patchProfile(accessToken, updateBody)
                .spec(invalidEmailResponseSpec)
                .extract().as(InvalidEmailResponseModel.class);
    }

    private ValidatableResponse patchProfile(String accessToken, Object body) {
        return given(baseRequestSpec)
                .auth().oauth2(accessToken)
                .body(body)
                .when()
                .patch("users/me/")
                .then();
    }
}
