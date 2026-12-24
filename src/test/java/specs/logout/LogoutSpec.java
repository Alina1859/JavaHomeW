package specs.logout;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

public class LogoutSpec {

    public static final ResponseSpecification successfulLogoutResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .build();

    public static final ResponseSpecification revokedRefreshTokenResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_UNAUTHORIZED)
                .build();
}
