package pages;

import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static helpers.TestData.TEST_PASSWORD;

public class AuthPage extends BasePage {

    @Step("[UI] Регистрируем пользователя {username}")
    public AuthPage register(String username) {
        open("/signup");
        fillCredentials(username);
        $("[data-testid=confirm-password-input]").setValue(TEST_PASSWORD);
        $("[data-testid=signup-button]").click();
        return this;
    }

    @Step("[UI] Входим под логином {username}")
    public AuthPage login(String username) {
        open("/signin");
        fillCredentials(username);
        $("[data-testid=submit-button]").click();
        return this;
    }

    private void fillCredentials(String username) {
        $("[data-testid=username-input]").setValue(username);
        $("[data-testid=password-input]").setValue(TEST_PASSWORD);
    }

    @Step("[UI] Проверяем логин в профиле")
    public void checkProfile(String username) {
        $("[data-testid=profile-link]").click();
        $(".profile-view .info-item .value").shouldHave(exactText(username));
    }
}
