package qa.guru.owner.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.aeonbits.owner.ConfigFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.util.Map;
import java.util.function.Supplier;

public class WebDriverProvider implements Supplier<WebDriver> {

    private final WebDriverConfig config;

    public WebDriverProvider() {
        String url = System.getenv("SELENOID_URL");
        Map<String, String> remote = url == null || url.isBlank() ? Map.of() : Map.of("remoteUrl", url);
        this.config = ConfigFactory.create(WebDriverConfig.class, System.getProperties(), remote);
    }

    @Override
    public WebDriver get() {
        WebDriver driver = createDriver();
        try {
            driver.get(config.getBaseUrl());
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }

    public WebDriver createDriver() {
        switch (config.getBrowser()) {
            case CHROME:
                ChromeOptions chrome = new ChromeOptions();
                setBrowserVersion(chrome);
                if (config.isRemote()) {
                    return new RemoteWebDriver(config.getRemoteURL(), chrome);
                }
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(chrome);

            case FIREFOX:
                FirefoxOptions firefox = new FirefoxOptions();
                setBrowserVersion(firefox);
                if (config.isRemote()) {
                    return new RemoteWebDriver(config.getRemoteURL(), firefox);
                }
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver(firefox);

            default:
                throw new IllegalArgumentException("Unknown browser: " + config.getBrowser());
        }
    }

    private void setBrowserVersion(AbstractDriverOptions<?> options) {
        if (!"auto".equals(config.getBrowserVersion())) {
            options.setBrowserVersion(config.getBrowserVersion());
        }
    }
}
