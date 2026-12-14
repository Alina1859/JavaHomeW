package helpers;

import api.ApiClient;
import io.restassured.RestAssured;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

public class BaseTest {

    protected static final String REGISTER = "register";
    protected static final String LOGIN = "login";

    protected final ApiClient api = new ApiClient();
    protected final DataGenerator data = new DataGenerator();

    protected Integer userId;
    protected String accessToken;
    protected String refreshToken;
    protected String username;
    protected String password;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = System.getProperty("baseUrl", "https://book-club.qa.guru");
    }

    @BeforeEach
    public void prepareTestData(TestInfo testInfo) {
        username = data.username();
        password = data.password();

        boolean requiresLogin = testInfo.getTags().contains(LOGIN);
        if (requiresLogin || testInfo.getTags().contains(REGISTER)) {
            register();
        }
        if (requiresLogin) {
            login();
        }
    }

    private void register() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = api.users.register(registrationData);

        userId = registrationResponse.id();
    }

    private void login() {
        LoginBodyModel loginData = new LoginBodyModel(username, password);

        SuccessfulLoginResponseModel loginResponse = api.auth.login(loginData);

        accessToken = loginResponse.access();
        refreshToken = loginResponse.refresh();
    }
}
