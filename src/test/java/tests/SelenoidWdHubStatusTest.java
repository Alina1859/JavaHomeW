package tests;

import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

class SelenoidWdHubStatusTest {

    private static final String STATUS_URL = "https://selenoid.qa.guru/wd/hub/status";

    private static RequestSpecification authorized() {
        return given()
                .auth().basic(
                        System.getProperty("selenoidUser", "user1"),
                        System.getProperty("selenoidPassword", "1234"));
    }

    @Test
    void statusMessageContainsBuildVersion() {
        authorized()
                .when()
                .get(STATUS_URL)
                .then()
                .statusCode(200)
                .body("value.message", containsString("Selenoid 1.11.3 built at"));
    }

    @Test
    void statusReadyIsTrue() {
        authorized()
                .when()
                .get(STATUS_URL)
                .then()
                .statusCode(200)
                .body("value.ready", is(true));
    }

    @Test
    void statusResponseMatchesJsonSchema() {
        authorized()
                .when()
                .get(STATUS_URL)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/selenoid_wd_hub_status_schema.json"));
    }

    @Test
    void statusWithoutCredentialsReturns401() {
        given()
                .when()
                .get(STATUS_URL)
                .then()
                .statusCode(401);
    }

    @Test
    void statusWithWrongPasswordReturns401() {
        given()
                .auth().basic(
                        System.getProperty("selenoidUser", "user1"),
                        "wrong-password")
                .when()
                .get(STATUS_URL)
                .then()
                .statusCode(401);
    }

    @Test
    void unknownPathReturns404() {
        authorized()
                .when()
                .get(STATUS_URL + "/not_existed")
                .then()
                .statusCode(404);
    }
}
