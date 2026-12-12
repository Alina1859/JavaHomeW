package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.registration.RegistrationBodyModel;
import models.registration.RegistrationErrorResponseModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static helpers.DataTest.REGISTRATION_EXISTING_USER_ERROR;
import static helpers.DataTest.REGISTRATION_IP_REGEXP;
import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Регистрация")
public class RegistrationTests extends BaseTest {

    @Test
    @Description("POST /users/register/ возвращает 201, положительный id, переданный username, пустые поля профиля и корректный IPv4-адрес.")
    @DisplayName("[API] Успешная регистрация")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = api.registration.register(registrationData);

        assertThat(registrationResponse.id()).isGreaterThan(0);
        assertThat(registrationResponse.username()).isEqualTo(username);
        assertThat(registrationResponse.firstName()).isEmpty();
        assertThat(registrationResponse.lastName()).isEmpty();
        assertThat(registrationResponse.email()).isEmpty();
        assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }

    @Test
    @Description("POST /users/register/ с уже зарегистрированным username возвращает 400 и сообщение о занятом имени.")
    @DisplayName("[API] Регистрация с занятым именем")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        RegistrationErrorResponseModel response = api.registration.registerExistingUser(registrationData);

        assertThat(response.username()).contains(REGISTRATION_EXISTING_USER_ERROR);
    }

    @Test
    @Description("POST /users/register/ без поля username возвращает 400 и указывает, что имя пользователя обязательно.")
    @DisplayName("[API] Регистрация без имени пользователя")
    @Severity(SeverityLevel.NORMAL)
    public void registrationWithoutUsernameTest() {
        RegistrationErrorResponseModel response = api.registration.registerWithoutUsername(password);

        assertThat(response.username()).contains(REQUIRED_FIELD_ERROR);
    }
}
