package specs;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.filter.log.LogDetail.ALL;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class AccountsSpec {
    public static final RequestSpecification accountsRequestSpec = new RequestSpecBuilder()
            .setBasePath("/apitest/accounts")
            .setAccept(JSON)
            .log(ALL)
            .build();

    public static final ResponseSpecification accountsListResponseSpec = responseSpec("schemas/accounts-list.json");
    public static final ResponseSpecification accountResponseSpec = responseSpec("schemas/account.json");

    private static ResponseSpecification responseSpec(String schema) {
        return new ResponseSpecBuilder()
                .log(ALL)
                .expectStatusCode(200)
                .expectBody(matchesJsonSchemaInClasspath(schema))
                .build();
    }
}
