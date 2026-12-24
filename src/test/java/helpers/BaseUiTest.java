package helpers;

import allure.Attach;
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
import pages.BasePage;
import pages.ClubPage;

import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.WebDriverRunner.hasWebDriverStarted;

@Tag("ui")
public abstract class BaseUiTest extends BaseTest {

    protected final ClubPage clubPage = new ClubPage();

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
                options = new ChromeOptions()
                        .addArguments("--disable-dev-shm-usage", "--no-sandbox");
                options.setCapability("se:cdpEnabled", false);
            }

            options.setCapability("selenoid:options", Map.of(
                    "enableVNC", true,
                    "enableVideo", true
            ));
        }

        Configuration.browserCapabilities = options;
    }

    @BeforeEach
    protected void prepareBrowser() {
        if (accessToken != null) {
            BasePage.setSession(registeredUser, accessToken, refreshToken);
        }

        SelenideLogger.addListener(
                "AllureSelenide",
                new AllureSelenide()
                        .screenshots(true)
                        .savePageSource(true)
        );
    }

    @AfterEach
    protected void addAttachments() {
        try {
            if (hasWebDriverStarted()) {
                Attach.screenshotAs("Last screenshot");
                Attach.pageSource();
                Attach.browserConsoleLogs();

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
