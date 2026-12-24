package helpers;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.WebDriverRunner.hasWebDriverStarted;

@Tag("ui")
public abstract class BaseUiTest extends BaseTest {

    @BeforeAll
    protected static void configureBrowser() {
        Configuration.baseUrl = RestAssured.baseURI;
        Configuration.remote = System.getProperty("remote", System.getenv("SELENOID_URL"));
        Configuration.browser = System.getProperty("browser", "chrome");
        Configuration.browserVersion = System.getProperty("browserVersion");
        Configuration.headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        Configuration.browserSize = System.getProperty("browserSize", "1920x1080");
        Configuration.pageLoadStrategy = "eager";
        Configuration.timeout = 15000;

        MutableCapabilities options = new MutableCapabilities();
        if (Configuration.remote != null) {
            if ("chrome".equalsIgnoreCase(Configuration.browser)) {
                options = new ChromeOptions().addArguments("--disable-dev-shm-usage", "--no-sandbox");
                options.setCapability("se:cdpEnabled", false);
            }
            options.setCapability("selenoid:options", Map.of("enableVNC", true, "enableVideo", true));
        }
        Configuration.browserCapabilities = options;
    }

    @BeforeEach
    protected void prepareBrowser() {
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(true));
        if (accessToken != null) {
            open("/");
            executeJavaScript("""
                    localStorage.setItem('book_club_auth', JSON.stringify({
                        user: {id: arguments[0], username: arguments[1]},
                        accessToken: arguments[2],
                        refreshToken: arguments[3],
                        isAuthenticated: true
                    }));
                    """, userId, username, accessToken, refreshToken);
        }
    }

    @AfterEach
    protected void addAttachments() {
        try {
            if (hasWebDriverStarted()) {
                Attach.screenshotAs("Last screenshot");
                Attach.pageSource();
                if (Configuration.remote != null) {
                    Attach.addVideo();
                }
            }
        } finally {
            SelenideLogger.removeListener("AllureSelenide");
            closeWebDriver();
        }
    }
}
