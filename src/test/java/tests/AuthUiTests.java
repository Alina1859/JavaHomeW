package tests;

import helpers.BaseUiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.AuthPage;

@Feature("Регистрация и вход")
public class AuthUiTests extends BaseUiTest {

    private final AuthPage authPage = new AuthPage();

    @Test
    @DisplayName("[UI] Регистрация нового пользователя")
    @Description("После отправки формы регистрации пользователь видит свой логин в профиле.")
    @Severity(SeverityLevel.CRITICAL)
    public void registerUserViaUiTest() {
        authPage.register(username)
                .checkProfile(username);
    }

    @Test
    @Tag(REGISTER)
    @DisplayName("[UI] Вход зарегистрированного пользователя")
    @Description("Пользователь входит через форму с данными созданного через API аккаунта и открывает свой профиль.")
    @Severity(SeverityLevel.CRITICAL)
    public void loginViaUiTest() {
        authPage.login(username)
                .checkProfile(username);
    }
}
