package specs.login;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static specs.BaseSpec.responseWithSchema;

public class LoginSpec {

    public static final ResponseSpecification successfulLoginResponseSpec =
            responseWithSchema(HTTP_OK, "schemas/login/successful_login_response_schema.json");

    public static final ResponseSpecification wrongCredentialsLoginResponseSpec =
            responseWithSchema(HTTP_UNAUTHORIZED, "schemas/login/wrong_credentials_login_response_schema.json");
}
