package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.user.UpdateUserSpec.invalidEmailResponseSpec;
import static specs.user.UpdateUserSpec.updatedProfileResponseSpec;

@Feature("Профиль пользователя")
public class UpdateUserTests extends BaseTest {

    @Test
    @Description("PATCH /users/me/ возвращает обновлённое имя. Последующий GET /users/me/ подтверждает, что имя сохранилось у того же пользователя.")
    @DisplayName("[API] Изменение имени в профиле")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateFirstNameTest() {
        step("Обновить имя пользователя и проверить ответ (200)", () -> {
            given(baseRequestSpec)
                    .auth().oauth2(accessToken)
                    .body(Map.of("firstName", firstName))
                    .when()
                    .patch("users/me/")
                    .then()
                    .spec(updatedProfileResponseSpec(username, firstName));
        });

        step("Запросить профиль и проверить сохранённое имя (200)", () -> {
            given(baseRequestSpec)
                    .auth().oauth2(accessToken)
                    .when()
                    .get("users/me/")
                    .then()
                    .spec(updatedProfileResponseSpec(username, firstName));
        });
    }

    @Test
    @Description("PATCH /users/me/ с email без символа @ возвращает 400 и сообщение о неверном формате адреса в поле email.")
    @DisplayName("[API] Обновление профиля с некорректным email")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateUserWithInvalidEmailTest() {
        step("Отправить некорректный email и проверить ошибку поля email (400)", () -> {
            String invalidEmail = "wrong-" + email.replace("@", "");
            given(baseRequestSpec)
                    .auth().oauth2(accessToken)
                    .body(Map.of("email", invalidEmail))
                    .when()
                    .patch("users/me/")
                    .then()
                    .spec(invalidEmailResponseSpec);
        });
    }
}
