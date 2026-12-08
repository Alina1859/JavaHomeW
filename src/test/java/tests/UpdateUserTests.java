package tests;

import helpers.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.user.UpdateUserSpec.invalidEmailResponseSpec;
import static specs.user.UpdateUserSpec.updatedProfileResponseSpec;

public class UpdateUserTests extends BaseTest {

    @Test
    @DisplayName("Новое имя сохраняется в профиле пользователя")
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateFirstNameTest() {
        given(baseRequestSpec)
                .auth().oauth2(accessToken)
                .body(Map.of("firstName", firstName))
                .when()
                .patch("users/me/")
                .then()
                .spec(updatedProfileResponseSpec(username, firstName));

        given(baseRequestSpec)
                .auth().oauth2(accessToken)
                .when()
                .get("users/me/")
                .then()
                .spec(updatedProfileResponseSpec(username, firstName));
    }

    @Test
    @DisplayName("При обновлении профиля API отклоняет некорректный email")
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateUserWithInvalidEmailTest() {
        String invalidEmail = "wrong-" + email.replace("@", "");
        given(baseRequestSpec)
                .auth().oauth2(accessToken)
                .body(Map.of("email", invalidEmail))
                .when()
                .patch("users/me/")
                .then()
                .spec(invalidEmailResponseSpec);
    }
}
