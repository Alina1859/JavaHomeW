package tests;

import helpers.BaseTest;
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

import static helpers.DataTest.INVALID_EMAIL_ERROR;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Профиль пользователя")
public class UpdateUserTests extends BaseTest {

    @Test
    @Description("PATCH /users/me/ возвращает обновлённое имя. Последующий GET /users/me/ подтверждает, что имя сохранилось у того же пользователя.")
    @DisplayName("[API] Изменение имени в профиле")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateFirstNameTest() {
        UpdateFirstNameBodyModel updateData = new UpdateFirstNameBodyModel(firstName);

        UserProfileResponseModel updatedProfile = api.users.updateFirstName(accessToken, updateData);

        assertThat(updatedProfile.username()).isEqualTo(username);
        assertThat(updatedProfile.firstName()).isEqualTo(firstName);

        UserProfileResponseModel savedProfile = api.users.getProfile(accessToken);

        assertThat(savedProfile.username()).isEqualTo(username);
        assertThat(savedProfile.firstName()).isEqualTo(firstName);
    }

    @Test
    @Description("PATCH /users/me/ с email без символа @ возвращает 400 и сообщение о неверном формате адреса в поле email.")
    @DisplayName("[API] Обновление профиля с некорректным email")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    @Tag(LOGIN)
    public void updateUserWithInvalidEmailTest() {
        String invalidEmail = "wrong-" + email.replace("@", "");
        UpdateEmailBodyModel updateData = new UpdateEmailBodyModel(invalidEmail);

        InvalidEmailResponseModel response = api.users.updateWithInvalidEmail(accessToken, updateData);

        assertThat(response.email()).contains(INVALID_EMAIL_ERROR);
    }
}
