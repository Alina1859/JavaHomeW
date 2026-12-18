package specs.logout;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;

import static io.restassured.filter.log.LogDetail.ALL;

public class LogoutSpec {
    public static final ResponseSpecification successfulLogoutResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HttpStatus.SC_OK)
            .build();

    public static final ResponseSpecification revokedRefreshTokenResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HttpStatus.SC_UNAUTHORIZED)
            .build();
}
