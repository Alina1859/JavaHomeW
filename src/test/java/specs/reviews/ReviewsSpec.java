package specs.reviews;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_OK;

public class ReviewsSpec {

    public static final ResponseSpecification successfulCreateReviewResponseSpec = reviewResponse(HTTP_CREATED);
    public static final ResponseSpecification successfulReviewResponseSpec = reviewResponse(HTTP_OK);

    private static ResponseSpecification reviewResponse(int statusCode) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(statusCode)
                .expectBody(matchesJsonSchemaInClasspath(
                        "schemas/reviews/review_response_schema.json"
                ))
                .build();
    }
}
