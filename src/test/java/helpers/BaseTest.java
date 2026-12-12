package helpers;

import api.ApiClient;
import io.restassured.RestAssured;
import net.datafaker.Faker;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.registration.RegistrationBodyModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

public class BaseTest {

    protected static final String REGISTER = "register";
    protected static final String LOGIN = "login";

    protected final ApiClient api = new ApiClient();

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
        api.registration.register(new RegistrationBodyModel(username, password));
    }

    private void login() {
        SuccessfulLoginResponseModel loginResponse = api.auth.login(new LoginBodyModel(username, password));

        accessToken = loginResponse.access();
        refreshToken = loginResponse.refresh();
    }
}
