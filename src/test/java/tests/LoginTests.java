package tests;

import helpers.BaseTest;
import io.restassured.http.ContentType;
import models.login.LoginBodyModel;
import models.login.LoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.Test;

import static helpers.DataTest.*;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;

public class LoginTests extends BaseTest {

    @Test
    public void successfulLoginTest() {

        RegistrationBodyModel user = new RegistrationBodyModel(username, password);

        given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(user)
                .basePath("/api/v1")
                .when()
                .post("users/register/")
                .then()
                .log().all()
                .statusCode(201);

        LoginBodyModel loginData = new LoginBodyModel(username, password);

        LoginResponseModel loginResponse = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(loginData)
                .basePath("/api/v1")
                .when()
                .post("auth/token/")
                .then()
                .log().all()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/login/successful_login_response_schema.json"))
                .body("access", notNullValue())
                .body("refresh", notNullValue())
                .extract().as(LoginResponseModel.class);

        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();

        assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    public void wrongCredentialsLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(LOGIN_USERNAME, LOGIN_WRONG_PASSWORD);

        WrongCredentialsLoginResponseModel loginResponse = given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(loginData)
                .basePath("/api/v1")
                .when()
                .post("auth/token/")
                .then()
                .log().all()
                .statusCode(401)
                .body(matchesJsonSchemaInClasspath("schemas/login/wrong_credentials_login_response_schema.json"))
                .extract().as(WrongCredentialsLoginResponseModel.class);

        String expectedDetailError = LOGIN_WRONG_CREDENTIALS_ERROR;
        String actualDetailError = loginResponse.detail();
        assertThat(actualDetailError).isEqualTo(expectedDetailError);
    }
}
