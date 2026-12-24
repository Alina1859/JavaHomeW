package allure;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import static com.codeborne.selenide.Selenide.getWebDriverLogs;
import static com.codeborne.selenide.Selenide.sessionId;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;
import static org.openqa.selenium.logging.LogType.BROWSER;

public final class Attach {

    private Attach() {}

    @Attachment(value = "{name}", type = "image/png", fileExtension = ".png")
    public static byte[] screenshotAs(String name) {
        return ((TakesScreenshot) getWebDriver()).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Page source", type = "text/plain", fileExtension = ".txt")
    public static byte[] pageSource() {
        return getWebDriver().getPageSource().getBytes(StandardCharsets.UTF_8);
    }

    @Attachment(value = "Browser console logs", type = "text/plain", fileExtension = ".txt")
    public static String browserConsoleLogs() {
        return String.join("\n", getWebDriverLogs(BROWSER));
    }

    @Attachment(value = "Video", type = "text/html", fileExtension = ".html")
    public static String addVideo() {
        URI remote = URI.create(Configuration.remote);
        String port = remote.getPort() == -1 ? "" : ":" + remote.getPort();
        String url = remote.getScheme() + "://" + remote.getHost() + port
                + "/video/" + sessionId() + ".mp4";

        return "<video controls width=\"100%\" src=\"" + url + "\"></video>";
    }
}
