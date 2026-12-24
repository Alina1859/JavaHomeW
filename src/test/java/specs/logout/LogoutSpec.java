package specs.logout;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static specs.BaseSpec.responseWithStatus;

public class LogoutSpec {

    public static final ResponseSpecification successfulLogoutResponseSpec =
            responseWithStatus(HTTP_OK);

    public static final ResponseSpecification revokedRefreshTokenResponseSpec =
            responseWithStatus(HTTP_UNAUTHORIZED);
}
