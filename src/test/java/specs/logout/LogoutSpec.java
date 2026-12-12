package specs.logout;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.HTTP_OK;
import static helpers.DataTest.HTTP_UNAUTHORIZED;
import static io.restassured.filter.log.LogDetail.ALL;

public class LogoutSpec {
    public static final ResponseSpecification successfulLogoutResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_OK)
            .build();

    public static final ResponseSpecification revokedRefreshTokenResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_UNAUTHORIZED)
            .build();
}
