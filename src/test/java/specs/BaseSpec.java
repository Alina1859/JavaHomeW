package specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.REQUIRED_FIELD_ERROR;
import static io.restassured.RestAssured.with;
import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.hasItem;

public class BaseSpec {

    public static final RequestSpecification baseRequestSpec = with()
            .log().all()
            .contentType(JSON)
            .basePath("/api/v1");

    public static ResponseSpecification missingFieldResponseSpec(String field) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(400)
                .expectBody(field, hasItem(REQUIRED_FIELD_ERROR))
                .build();
    }
}
