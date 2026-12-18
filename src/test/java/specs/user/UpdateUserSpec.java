package specs.user;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;

import static helpers.DataTest.INVALID_EMAIL_ERROR;
import static io.restassured.filter.log.LogDetail.ALL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

public class UpdateUserSpec {
    public static ResponseSpecification updatedProfileResponseSpec(String username, String firstName) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(HttpStatus.SC_OK)
                .expectBody("username", equalTo(username))
                .expectBody("firstName", equalTo(firstName))
                .build();
    }

    public static final ResponseSpecification invalidEmailResponseSpec = new ResponseSpecBuilder()
            .log(ALL)
            .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
            .expectBody("email", hasItem(INVALID_EMAIL_ERROR))
            .build();
}
