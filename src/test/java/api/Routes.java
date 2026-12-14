package api;

public final class Routes {
    public static final String LOGIN = "/auth/token/";
    public static final String REFRESH_TOKEN = "/auth/token/refresh/";
    public static final String LOGOUT = "/auth/logout/";
    public static final String REGISTER = "/users/register/";
    public static final String PROFILE = "/users/me/";
    public static final String CLUBS = "/clubs/";

    public static final String CLUB_BY_ID = CLUBS + "{id}/";

    private Routes() {}
}
