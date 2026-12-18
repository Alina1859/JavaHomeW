package specs.registration;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;

import static helpers.DataTest.REGISTRATION_EXISTING_USER_ERROR;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.hasItem;

public class RegistrationSpec {
    public static ResponseSpecification userCreatedResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HttpStatus.SC_CREATED)
            .build();

    public static ResponseSpecification successfulRegistrationResponseSpec = new ResponseSpecBuilder()
            .addResponseSpecification(userCreatedResponseSpec)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/successful_registration_response_schema.json"))
            .build();

    public static ResponseSpecification existingUserResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
            .expectBody(matchesJsonSchemaInClasspath("schemas/registration/existing_user_registration_response_schema.json"))
            .expectBody("username", hasItem(REGISTRATION_EXISTING_USER_ERROR))
            .build();
}
