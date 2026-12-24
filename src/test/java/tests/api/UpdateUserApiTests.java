package tests.api;

import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.user.InvalidEmailResponseModel;
import models.user.UpdateEmailBodyModel;
import models.user.UpdateFirstNameBodyModel;
import models.user.UserProfileResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static helpers.TestData.INVALID_EMAIL_ERROR;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Профиль пользователя")
public class UpdateUserApiTests extends BaseApiTest {

    @Test
    @Description("PATCH /users/me/ возвращает обновлённое имя. "
            + "Последующий GET /users/me/ подтверждает, что имя сохранилось у того же пользователя.")
    @DisplayName("[API] Изменение имени в профиле")
    @Severity(SeverityLevel.NORMAL)
    @Tag(LOGIN)
    public void updateFirstNameTest() {
        String firstName = data.firstName();
        UpdateFirstNameBodyModel updateData = new UpdateFirstNameBodyModel(firstName);

        UserProfileResponseModel updatedProfile =
                api.users.updateFirstName(accessToken, updateData);

        step("Проверяем логин и новое имя в ответе на PATCH", () -> {
            assertThat(updatedProfile.username()).isEqualTo(username);
            assertThat(updatedProfile.firstName()).isEqualTo(firstName);
        });

        UserProfileResponseModel savedProfile = api.users.getProfile(accessToken);

        step("Проверяем, что GET возвращает новое имя для того же пользователя", () -> {
            assertThat(savedProfile.username()).isEqualTo(username);
            assertThat(savedProfile.firstName()).isEqualTo(firstName);
        });
    }

    @Test
    @Description("PATCH /users/me/ с email без символа @ возвращает 400 и сообщение о "
            + "неверном формате адреса в поле email.")
    @DisplayName("[API] Обновление профиля с некорректным email")
    @Severity(SeverityLevel.NORMAL)
    @Tag(LOGIN)
    public void updateUserWithInvalidEmailTest() {
        String invalidEmail = data.invalidEmail();
        UpdateEmailBodyModel updateData = new UpdateEmailBodyModel(invalidEmail);

        InvalidEmailResponseModel response =
                api.users.updateWithInvalidEmail(accessToken, updateData);

        step("Проверяем сообщение о неверном формате почты", () -> {
            assertThat(response.email()).contains(INVALID_EMAIL_ERROR);
        });
    }
}
