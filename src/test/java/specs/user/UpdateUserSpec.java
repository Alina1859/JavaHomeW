package specs.user;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.HTTP_BAD_REQUEST;
import static helpers.DataTest.HTTP_OK;
import static io.restassured.filter.log.LogDetail.ALL;

public class UpdateUserSpec {
    public static final ResponseSpecification profileResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_OK)
            .build();

    public static final ResponseSpecification invalidEmailResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_BAD_REQUEST)
            .build();
}
