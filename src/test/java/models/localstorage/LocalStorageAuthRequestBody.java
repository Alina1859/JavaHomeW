package models.localstorage;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.json.JsonMapper;

public record LocalStorageAuthRequestBody(
        UserData user,
        String accessToken,
        String refreshToken,
        @JsonProperty("isAuthenticated") boolean authenticated
) {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    public String toJson() {
        return JSON.writeValueAsString(this);
    }
}
