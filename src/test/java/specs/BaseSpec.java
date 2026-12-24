package specs;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static allure.CustomAllureListener.withCustomTemplate;
import static helpers.TestData.REQUIRED_FIELD_ERROR;
import static io.restassured.RestAssured.given;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.hasItem;

public class BaseSpec {

    public static final RequestSpecification baseRequestSpec = new RequestSpecBuilder()
            .addFilter(withCustomTemplate())
            .log(ALL)
            .setContentType(JSON)
            .build();

    public static RequestSpecification authorizedRequest(String accessToken) {
        return given(baseRequestSpec).auth().oauth2(accessToken);
    }

    private static ResponseSpecBuilder responseBuilder(int statusCode) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(statusCode);
    }

    public static ResponseSpecification responseWithStatus(int statusCode) {
        return responseBuilder(statusCode).build();
    }

    public static ResponseSpecification responseWithSchema(int statusCode, String schema) {
        return responseBuilder(statusCode)
                .expectBody(matchesJsonSchemaInClasspath(schema))
                .build();
    }

    public static ResponseSpecification noContentResponse() {
        return responseBuilder(HTTP_NO_CONTENT)
                .expectBody(emptyString())
                .build();
    }

    public static ResponseSpecification missingFieldResponseSpec(String field) {
        return responseBuilder(HTTP_BAD_REQUEST)
                .expectBody(field, hasItem(REQUIRED_FIELD_ERROR))
                .build();
    }
}
