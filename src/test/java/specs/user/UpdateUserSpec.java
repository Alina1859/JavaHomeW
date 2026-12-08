package specs.user;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

import static helpers.DataTest.INVALID_EMAIL_ERROR;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

public class UpdateUserSpec {
    public static ResponseSpecification updatedProfileResponseSpec(String username, String firstName) {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectBody("username", equalTo(username))
                .expectBody("firstName", equalTo(firstName))
                .build();
    }

    public static final ResponseSpecification invalidEmailResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(400)
            .expectBody("email", hasItem(INVALID_EMAIL_ERROR))
            .build();
}
