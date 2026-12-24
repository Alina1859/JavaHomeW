package specs.clubs;

import io.restassured.specification.ResponseSpecification;

import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static specs.BaseSpec.noContentResponse;
import static specs.BaseSpec.responseWithSchema;
import static specs.BaseSpec.responseWithStatus;

public class ClubsSpec {

    public static final ResponseSpecification successfulClubsListResponseSpec =
            responseWithSchema(HTTP_OK, "schemas/clubs/clubs_list_response_schema.json");

    public static final ResponseSpecification successfulCreateClubResponseSpec =
            responseWithSchema(HTTP_CREATED, "schemas/clubs/club_response_schema.json");

    public static final ResponseSpecification unauthorizedCreateClubResponseSpec =
            responseWithStatus(HTTP_UNAUTHORIZED);

    public static final ResponseSpecification successfulClubResponseSpec =
            responseWithSchema(HTTP_OK, "schemas/clubs/club_response_schema.json");

    public static final ResponseSpecification noContentResponseSpec =
            noContentResponse();

    public static final ResponseSpecification clubNotFoundResponseSpec =
            responseWithStatus(HTTP_NOT_FOUND);
}
