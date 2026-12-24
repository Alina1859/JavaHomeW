package specs.login;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

public class LoginSpec {

    public static ResponseSpecification successfulLoginResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/login/successful_login_response_schema.json"
                ))
                .build();

    public static ResponseSpecification wrongCredentialsLoginResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_UNAUTHORIZED)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/login/wrong_credentials_login_response_schema.json"
                ))
                .build();
}
