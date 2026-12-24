package pages;

import api.Routes;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static helpers.TestData.TEST_PASSWORD;

public class AuthPage extends BasePage {

    private final SelenideElement
            usernameInput = $("[data-testid=username-input]"),
            passwordInput = $("[data-testid=password-input]"),
            confirmPasswordInput = $("[data-testid=confirm-password-input]"),
            signUpButton = $("[data-testid=signup-button]"),
            signInButton = $("[data-testid=submit-button]"),
            profileLink = $("[data-testid=profile-link]"),
            profileUsername = $(".profile-view .info-item .value");

    @Step("[UI] Регистрируем пользователя {username}")
    public AuthPage register(String username) {
        open(Routes.Ui.SIGN_UP);
        fillCredentials(username);
        confirmPasswordInput.setValue(TEST_PASSWORD);
        signUpButton.click();
        return this;
    }

    @Step("[UI] Входим под логином {username}")
    public AuthPage login(String username) {
        open(Routes.Ui.SIGN_IN);
        fillCredentials(username);
        signInButton.click();
        return this;
    }

    private void fillCredentials(String username) {
        usernameInput.setValue(username);
        passwordInput.setValue(TEST_PASSWORD);
    }

    @Step("[UI] Проверяем логин в профиле")
    public void checkProfile(String username) {
        profileLink.click();
        profileUsername.shouldHave(exactText(username));
    }
}
