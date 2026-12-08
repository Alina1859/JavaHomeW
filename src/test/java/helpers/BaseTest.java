package helpers;

import io.restassured.RestAssured;
import net.datafaker.Faker;
import models.login.LoginBodyModel;
import models.login.LoginResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import static io.restassured.RestAssured.given;
import static specs.BaseSpec.baseRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.registration.RegistrationSpec.userCreatedResponseSpec;

public class BaseTest {

    protected static final String REGISTER = "register";
    protected static final String LOGIN = "login";

    protected String accessToken;
    protected String refreshToken;
    protected String username;
    protected String password;
    protected String firstName;
    protected String email;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://book-club.qa.guru";
    }

    @BeforeEach
    public void prepareTestData(TestInfo testInfo) {
        Faker faker = new Faker();
        username = faker.credentials().username();
        password = faker.credentials().password();
        firstName = faker.name().firstName();
        email = faker.internet().emailAddress();
        if (testInfo.getTags().contains(REGISTER)) {
            register();
        }
        if (testInfo.getTags().contains(LOGIN)) {
            login();
        }
    }

    private void register() {
        given(baseRequestSpec)
                .body(new RegistrationBodyModel(username, password))
                .when()
                .post("users/register/")
                .then()
                .spec(userCreatedResponseSpec);
    }

    private void login() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        LoginResponseModel loginResponse = given(baseRequestSpec)
                .body(loginData)
                .when()
                .post("auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract().as(LoginResponseModel.class);

        accessToken = loginResponse.access();
        refreshToken = loginResponse.refresh();
    }
}
