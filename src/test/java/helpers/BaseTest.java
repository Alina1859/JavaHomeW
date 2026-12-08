package helpers;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;

public class BaseTest {
    @BeforeEach
    protected void beforeEach() {
        RestAssured.baseURI = "http://kn-ktapp.herokuapp.com";
    }
}
