package specs.user;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_OK;

public class UpdateUserSpec {

    public static final ResponseSpecification profileResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .build();

    public static final ResponseSpecification invalidEmailResponseSpec =
            new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_BAD_REQUEST)
                .build();
}
