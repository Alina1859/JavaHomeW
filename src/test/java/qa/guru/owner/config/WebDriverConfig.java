package qa.guru.owner.config;

import org.aeonbits.owner.Config;

import java.net.URL;

@Config.Sources({
        "classpath:${env}.properties",
        "classpath:local.properties"
})
public interface WebDriverConfig extends Config {

    @Key("baseUrl")
    @DefaultValue("https://github.com")
    String getBaseUrl();

    @Key("browser")
    Browser getBrowser();

    @Key("browserVersion")
    String getBrowserVersion();

    @Key("remote")
    boolean isRemote();

    @Key("remoteUrl")
    URL getRemoteURL();
}
