package helpers;

import api.ApiClient;
import io.restassured.RestAssured;
import models.clubs.ClubModel;
import models.clubs.CreateClubBodyModel;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import java.util.LinkedHashMap;
import java.util.Map;

import static helpers.TestData.TEST_PASSWORD;
import static org.junit.jupiter.api.Assertions.assertAll;

public abstract class BaseTest {

    protected static final String REGISTER = "register";
    protected static final String LOGIN = "login";
    protected static final String CREATE_CLUB = "create-club";

    protected final ApiClient api = new ApiClient();
    protected final DataGenerator data = new DataGenerator();

    private final Map<Integer, String> clubOwnerTokens = new LinkedHashMap<>();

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
            createdClub = createTestClub(data.randomClub());
        }
    }

    protected ClubModel createTestClub(CreateClubBodyModel body) {
        return createTestClub(accessToken, body);
    }

    protected ClubModel createTestClub(String ownerToken, CreateClubBodyModel body) {
        ClubModel club = api.clubs.createClub(ownerToken, body);
        trackClubForCleanup(club, ownerToken);
        return club;
    }

    protected void trackClubForCleanup(ClubModel club, String ownerToken) {
        clubOwnerTokens.put(club.id(), ownerToken);
    }

    protected void deleteTestClub(int clubId) {
        api.clubs.deleteClub(clubOwnerTokens.get(clubId), clubId);
        clubOwnerTokens.remove(clubId);
    }

    @AfterEach
    protected void deleteTestClubs() {
        assertAll("Удаление тестовых клубов", clubOwnerTokens.entrySet().stream()
                .map(entry -> () -> api.clubs.deleteClub(entry.getValue(), entry.getKey())));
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
