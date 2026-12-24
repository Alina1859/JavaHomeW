package specs.user;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_OK;
import static specs.BaseSpec.responseWithSchema;

public class UpdateUserSpec {

    public static final ResponseSpecification profileResponseSpec =
            responseWithSchema(HTTP_OK, "schemas/user/user_profile_response_schema.json");

    public static final ResponseSpecification invalidEmailResponseSpec =
            responseWithSchema(HTTP_BAD_REQUEST, "schemas/user/invalid_email_response_schema.json");
}
