package helpers;

import io.restassured.RestAssured;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public class BaseTest {

    protected String username;
    protected String password;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "https://book-club.qa.guru";
    }

    @BeforeEach
    public void prepareTestData() {
        Faker faker = new Faker();
        username = faker.credentials().username();
        password = faker.credentials().password();
    }

}
