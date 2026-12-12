package specs.registration;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.HTTP_BAD_REQUEST;
import static helpers.DataTest.HTTP_CREATED;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class RegistrationSpec {
    public static final ResponseSpecification successfulRegistrationResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_CREATED)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/successful_registration_response_schema.json"))
            .build();

    public static final ResponseSpecification existingUserResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_BAD_REQUEST)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/existing_user_registration_response_schema.json"))
            .build();

    public static final ResponseSpecification missingUsernameResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_BAD_REQUEST)
            .build();
}
