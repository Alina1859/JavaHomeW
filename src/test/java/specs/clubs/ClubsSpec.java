package specs.clubs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static org.hamcrest.Matchers.emptyString;

public class ClubsSpec {

    public static final ResponseSpecification successfulClubsListResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/clubs/clubs_list_response_schema.json"
                ))
                .build();

    public static final ResponseSpecification successfulCreateClubResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_CREATED)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/clubs/club_response_schema.json"
                ))
                .build();

    public static final ResponseSpecification unauthorizedCreateClubResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_UNAUTHORIZED)
                .build();

    public static final ResponseSpecification successfulClubResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/clubs/club_response_schema.json"
                ))
                .build();

    public static final ResponseSpecification noContentResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_NO_CONTENT)
                .expectBody(emptyString())
                .build();

    public static final ResponseSpecification clubNotFoundResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_NOT_FOUND)
                .build();
}
