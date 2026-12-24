package specs.registration;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static specs.BaseSpec.responseWithSchema;
import static specs.BaseSpec.responseWithStatus;

public class RegistrationSpec {

    public static final ResponseSpecification successfulRegistrationResponseSpec =
            responseWithSchema(HTTP_CREATED, "schemas/registration/successful_registration_response_schema.json");

    public static final ResponseSpecification existingUserResponseSpec =
            responseWithSchema(HTTP_BAD_REQUEST, "schemas/registration/existing_user_registration_response_schema.json");

    public static final ResponseSpecification missingUsernameResponseSpec =
            responseWithStatus(HTTP_BAD_REQUEST);
}
