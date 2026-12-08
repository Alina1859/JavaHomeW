package specs.logout;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static io.restassured.filter.log.LogDetail.ALL;
import static org.hamcrest.Matchers.hasItem;

public class LogoutSpec {
    public static final ResponseSpecification successfulLogoutResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(200)
            .build();

    public static final ResponseSpecification revokedRefreshTokenResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(401)
            .build();

    public static final ResponseSpecification missingRefreshTokenResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(400)
            .expectBody("refresh", hasItem(REQUIRED_FIELD_ERROR))
            .build();
}
