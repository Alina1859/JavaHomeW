package tests;

import helpers.BaseTest;
import io.restassured.http.ContentType;
import models.registration.ExistingUserResponseModel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.Test;

import static helpers.DataTest.REGISTRATION_EXISTING_USER_ERROR;
import static helpers.DataTest.REGISTRATION_IP_REGEXP;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

public class RegistrationTests extends BaseTest {

    @Test
    public void successfulRegistrationTest() {

        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(registrationData)
                .basePath("/api/v1")
                .when()
                .post("users/register/")
                .then()
                .log().all()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/registration/successful_registration_response_schema.json"))
                .body("id", notNullValue())
                .body("username", notNullValue())
                .body("firstName", notNullValue())
                .body("lastName", notNullValue())
                .body("email", notNullValue())
                .body("remoteAddr", notNullValue())
                .extract().as(SuccessfulRegistrationResponseModel.class);

        assertThat(registrationResponse.id()).isGreaterThan(0);
        assertThat(registrationResponse.username()).isEqualTo(username);
        assertThat(registrationResponse.firstName()).isNull();
        assertThat(registrationResponse.lastName()).isNull();
        assertThat(registrationResponse.email()).isNull();

        assertThat(registrationResponse.remoteAddr()).matches(REGISTRATION_IP_REGEXP);
    }

    @Test
    public void existingUserWrongRegistrationTest() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel firstRegistrationResponse = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(registrationData)
                .basePath("/api/v1")
                .when()
                .post("users/register/")
                .then()
                .log().all()
                .statusCode(201)
                .extract().as(SuccessfulRegistrationResponseModel.class);

        assertThat(firstRegistrationResponse.username()).isEqualTo(username);

        ExistingUserResponseModel secondRegistrationResponse = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(registrationData)
                .basePath("/api/v1")
                .when()
                .post("users/register/")
                .then()
                .log().all()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/registration/existing_user_registration_response_schema.json"))
                .body("username", hasItem(REGISTRATION_EXISTING_USER_ERROR))
                .body("username", notNullValue())
                .extract().as(ExistingUserResponseModel.class);

        String expectedError = REGISTRATION_EXISTING_USER_ERROR;
        String actualError = secondRegistrationResponse.username().get(0);
        assertThat(actualError).isEqualTo(expectedError);
    }
}
