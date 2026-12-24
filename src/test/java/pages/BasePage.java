package pages;

import models.localstorage.LocalStorageAuthRequestBody;
import models.localstorage.UserData;
import models.registration.SuccessfulRegistrationResponseModel;

import static com.codeborne.selenide.Selenide.localStorage;
import static com.codeborne.selenide.Selenide.open;
import static io.qameta.allure.Allure.step;

public abstract class BasePage {

    public static void setSession(
            SuccessfulRegistrationResponseModel user,
            String accessToken,
            String refreshToken
    ) {
        step("[UI] Устанавливаем сессию пользователя", () -> {
            var session = new LocalStorageAuthRequestBody(
                    UserData.from(user),
                    accessToken,
                    refreshToken,
                    true
            );

            openFavicon();
            setLocalStorage("book_club_auth", session.toJson());
        });
    }

    private static void openFavicon() {
        open("/favicon.ico");
    }

    private static void setLocalStorage(String key, String value) {
        localStorage().setItem(key, value);
    }
}
