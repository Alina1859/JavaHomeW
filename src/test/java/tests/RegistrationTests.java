package tests;

import helpers.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static helpers.DataTest.REGISTRATION_IP_REGEXP;
import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static specs.BaseSpec.baseRequestSpec;
import static specs.BaseSpec.missingFieldResponseSpec;
import static specs.registration.RegistrationSpec.*;

@Feature("Регистрация")
public class RegistrationTests extends BaseTest {

    @Test
    @Description("POST /users/register/ возвращает 201, положительный id, переданный username, пустые поля профиля и корректный IPv4-адрес.")
    @DisplayName("[API] Успешная регистрация")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = step(
                "Зарегистрировать пользователя и получить профиль (201)",
                () -> given(baseRequestSpec)
                        .body(registrationData)
                        .when()
                        .post("users/register/")
                        .then()
                        .spec(successfulRegistrationResponseSpec)
                        .extract().as(SuccessfulRegistrationResponseModel.class));

        step("Проверить идентификатор, логин, пустые поля и IP-адрес", () -> {
            assertThat(registrationResponse.id()).isGreaterThan(0);
            assertThat(registrationResponse.username()).isEqualTo(username);
            assertThat(registrationResponse.firstName()).isEmpty();
            assertThat(registrationResponse.lastName()).isEmpty();
            assertThat(registrationResponse.email()).isEmpty();

            assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
        });
    }

    @Test
    @Description("POST /users/register/ с уже зарегистрированным username возвращает 400 и сообщение о занятом имени.")
    @DisplayName("[API] Регистрация с занятым именем")
    @Severity(SeverityLevel.NORMAL)
    @Tag(REGISTER)
    public void existingUserWrongRegistrationTest() {
        step("Повторить регистрацию и проверить ошибку занятого имени (400)", () -> {
            RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

            given(baseRequestSpec)
                    .body(registrationData)
                    .when()
                    .post("users/register/")
                    .then()
                    .spec(existingUserResponseSpec);
        });
    }

    @Test
    @Description("POST /users/register/ без поля username возвращает 400 и указывает, что имя пользователя обязательно.")
    @DisplayName("[API] Регистрация без имени пользователя")
    @Severity(SeverityLevel.NORMAL)
    public void registrationWithoutUsernameTest() {
        step("Отправить регистрацию без имени и проверить ошибку поля username (400)", () -> {
            given(baseRequestSpec)
                    .body(Map.of("password", password))
                    .when()
                    .post("users/register/")
                    .then()
                    .spec(missingFieldResponseSpec("username"));
        });
    }
}
