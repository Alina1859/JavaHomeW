package api;

public final class Routes {

    public static final String LOGIN = "/auth/token/";
    public static final String REFRESH_TOKEN = "/auth/token/refresh/";
    public static final String LOGOUT = "/auth/logout/";

    public static final String REGISTER = "/users/register/";
    public static final String PROFILE = "/users/me/";

    public static final String CLUBS = "/clubs/";
    public static final String CLUB_BY_ID = CLUBS + "{id}/";
    public static final String CLUB_MEMBERSHIP = CLUB_BY_ID + "members/me/";

    public static final String REVIEWS = CLUBS + "reviews/";
    public static final String REVIEW_BY_ID = REVIEWS + "{id}/";

    public static final class Ui {

        public static final String HOME = "/";
        public static final String SIGN_UP = "/signup";
        public static final String SIGN_IN = "/signin";
        public static final String FAVICON = "/favicon.ico";

        public static String clubById(int clubId) {
            return "/clubs/" + clubId;
        }

        private Ui() {}
    }

    private Routes() {}
}
