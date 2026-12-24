package tests.api;

import helpers.BaseApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Feature("Выход из аккаунта")
public class LogoutApiTests extends BaseApiTest {

    @Test
    @Description("POST /auth/logout/ возвращает 200. "
            + "Попытка обновить сессию через POST /auth/token/refresh/ с тем же токеном возвращает 401.")
    @DisplayName("[API] Выход и отзыв refresh-токена")
    @Severity(SeverityLevel.CRITICAL)
    @Tag(LOGIN)
    public void successfulLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);

        api.auth.logout(logoutData);
        api.auth.refreshWithRevokedToken(logoutData);
    }

    @Test
    @Description("POST /auth/logout/ без поля refresh возвращает 400 и указывает, что токен обязателен.")
    @DisplayName("[API] Выход без refresh-токена")
    @Severity(SeverityLevel.NORMAL)
    public void logoutWithoutRefreshTokenTest() {
        api.auth.logoutWithoutRefreshToken();
    }
}
