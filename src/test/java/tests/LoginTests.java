package tests;

import helpers.BaseTest;
import models.login.LoginBodyModel;
import models.login.LoginResponseModel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static helpers.DataTest.LOGIN_TOKEN_PREFIX;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static specs.BaseSpec.baseRequestSpec;
import static specs.login.LoginSpec.*;

public class LoginTests extends BaseTest {

    @Test
    @Tag(REGISTER)
    public void successfulLoginTest() {

        LoginBodyModel loginData = new LoginBodyModel(username, password);

        LoginResponseModel loginResponse = given(baseRequestSpec)
                .body(loginData)
                .when()
                .post("auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().as(LoginResponseModel.class);

        String actualAccess = loginResponse.access();
        String actualRefresh = loginResponse.refresh();

        assertThat(actualAccess).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualRefresh).startsWith(LOGIN_TOKEN_PREFIX);
        assertThat(actualAccess).isNotEqualTo(actualRefresh);
    }

    @Test
    @Tag(REGISTER)
    public void wrongCredentialsLoginTest() {
        LoginBodyModel loginData = new LoginBodyModel(username, password + "-wrong");

        given(baseRequestSpec)
                .body(loginData)
                .when()
                .post("auth/token/")
                .then()
                .spec(wrongCredentialsLoginResponseSpec);
    }

    @Test
    public void loginWithoutPasswordTest() {
        given(baseRequestSpec)
                .body(Map.of("username", username))
                .when()
                .post("auth/token/")
                .then()
                .statusCode(400)
                .body("password", hasItem(REQUIRED_FIELD_ERROR));
    }
}
