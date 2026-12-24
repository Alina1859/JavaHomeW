package helpers;

import api.ApiClient;
import io.restassured.RestAssured;
import models.clubs.ClubModel;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import static helpers.TestData.TEST_PASSWORD;

public abstract class BaseTest {

    protected static final String REGISTER = "register";
    protected static final String LOGIN = "login";
    protected static final String CREATE_CLUB = "create-club";

    protected final ApiClient api = new ApiClient();
    protected final DataGenerator data = new DataGenerator();

    protected ClubModel createdClub;
    protected String username;
    protected SuccessfulRegistrationResponseModel registeredUser;
    protected Integer userId;
    protected String accessToken;
    protected String refreshToken;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = System.getProperty("baseUrl", "https://book-club.qa.guru");
        RestAssured.basePath = "/api/v1";
    }

    @BeforeEach
    protected void prepareTestData(TestInfo testInfo) {
        username = data.username();

        boolean requiresClub = testInfo.getTags().contains(CREATE_CLUB);
        boolean requiresLogin = requiresClub || testInfo.getTags().contains(LOGIN);

        if (requiresLogin || testInfo.getTags().contains(REGISTER)) {
            register();
        }

        if (requiresLogin) {
            login();
        }

        if (requiresClub) {
            createdClub = api.clubs.createClub(accessToken, data.randomClub());
        }
    }

    @AfterEach
    protected void deletePreparedClub() {
        if (createdClub != null) {
            api.clubs.deleteClub(accessToken, createdClub.id());
        }
    }

    private void register() {
        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, TEST_PASSWORD);

        registeredUser = api.users.register(registrationData);
        userId = registeredUser.id();
    }

    private void login() {
        LoginBodyModel loginData = new LoginBodyModel(username, TEST_PASSWORD);

        SuccessfulLoginResponseModel loginResponse = api.auth.login(loginData);

        accessToken = loginResponse.access();
        refreshToken = loginResponse.refresh();
    }
}
