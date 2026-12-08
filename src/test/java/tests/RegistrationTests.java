package tests;

import helpers.BaseTest;
import models.registration.SuccessfulRegistrationResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static helpers.DataTest.REGISTRATION_IP_REGEXP;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static specs.BaseSpec.baseRequestSpec;
import static specs.registration.RegistrationSpec.*;

public class RegistrationTests extends BaseTest {

    @Test
    public void successfulRegistrationTest() {

        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = given(baseRequestSpec)
                .body(registrationData)
                .when()
                .post("users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract().as(SuccessfulRegistrationResponseModel.class);

        assertThat(registrationResponse.id()).isGreaterThan(0);
        assertThat(registrationResponse.username()).isEqualTo(username);
        assertThat(registrationResponse.firstName()).isEmpty();
        assertThat(registrationResponse.lastName()).isEmpty();
        assertThat(registrationResponse.email()).isEmpty();

        assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }

    @Test
    @Tag(REGISTER)
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        given(baseRequestSpec)
                .body(registrationData)
                .when()
                .post("users/register/")
                .then()
                .spec(existingUserResponseSpec);
    }

    @Test
    public void registrationWithoutUsernameTest() {
        given(baseRequestSpec)
                .body(Map.of("password", password))
                .when()
                .post("users/register/")
                .then()
                .statusCode(400)
                .body("username", hasItem(REQUIRED_FIELD_ERROR));
    }
}
