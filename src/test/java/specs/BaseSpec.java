package specs;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static allure.CustomAllureListener.withCustomTemplate;
import static helpers.DataTest.HTTP_BAD_REQUEST;
import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.hasItem;

public class BaseSpec {

    public static final RequestSpecification baseRequestSpec = new RequestSpecBuilder()
            .addFilter(withCustomTemplate())
            .log(ALL)
            .setContentType(JSON)
            .setBasePath("/api/v1")
            .build();

    public static ResponseSpecification missingFieldResponseSpec(String field) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_BAD_REQUEST)
                .expectBody(field, hasItem(REQUIRED_FIELD_ERROR))
                .build();
    }
}
