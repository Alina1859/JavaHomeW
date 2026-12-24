package specs.reviews;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_FORBIDDEN;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static specs.BaseSpec.noContentResponse;
import static specs.BaseSpec.responseWithSchema;
import static specs.BaseSpec.responseWithStatus;

public class ReviewsSpec {

    public static final ResponseSpecification successfulCreateReviewResponseSpec =
            responseWithSchema(HTTP_CREATED, "schemas/reviews/review_response_schema.json");

    public static final ResponseSpecification successfulReviewResponseSpec =
            responseWithSchema(HTTP_OK, "schemas/reviews/review_response_schema.json");

    public static final ResponseSpecification deletedReviewSpec =
            noContentResponse();

    public static final ResponseSpecification reviewNotFoundSpec =
            responseWithStatus(HTTP_NOT_FOUND);

    public static final ResponseSpecification forbiddenDeleteSpec =
            responseWithStatus(HTTP_FORBIDDEN);

    public static final ResponseSpecification unauthorizedDeleteSpec =
            responseWithStatus(HTTP_UNAUTHORIZED);
}
