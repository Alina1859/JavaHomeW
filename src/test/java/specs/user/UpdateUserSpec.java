package specs.user;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.HTTP_BAD_REQUEST;
import static helpers.DataTest.HTTP_OK;
import static helpers.DataTest.INVALID_EMAIL_ERROR;
import static io.restassured.filter.log.LogDetail.ALL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

public class UpdateUserSpec {
    public static ResponseSpecification updatedProfileResponseSpec(String username, String firstName) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HTTP_OK)
                .expectBody("username", equalTo(username))
                .expectBody("firstName", equalTo(firstName))
                .build();
    }

    public static final ResponseSpecification invalidEmailResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HTTP_BAD_REQUEST)
            .expectBody("email", hasItem(INVALID_EMAIL_ERROR))
            .build();
}
