package util;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class DriverFactory {

    private static final Logger logger = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public WebDriver setDriver(String browser) {
        logger.info("Initializing {} driver", browser);

        try {
            WebDriver driver;
            switch (browser.toLowerCase()) {
                case "chrome": {
                    ChromeOptions options = new ChromeOptions();
                    options.addArguments(
                            "--no-sandbox",
                            "--disable-dev-shm-usage",
                            "--disable-gpu",
                            "--incognito"
                    );
                    if (Boolean.parseBoolean(ConfigManager.get("headless"))) {
                        options.addArguments("--headless=new");
                    }
                    driver = new ChromeDriver(options);
                    break;
                }
                case "firefox": {
                    FirefoxOptions options = new FirefoxOptions();
                    if (Boolean.parseBoolean(ConfigManager.get("headless"))) {
                        options.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(options);
                    break;
                }
                case "edge": {
                    EdgeOptions options = new EdgeOptions();
                    options.addArguments("--no-sandbox");
                    driver = new EdgeDriver(options);
                    break;
                }
                case "safari":
                    driver = new SafariDriver(new SafariOptions());
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported browser: " + browser);
            }

            driver.manage().deleteAllCookies();
            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(20));

            driverThreadLocal.set(driver);
            logger.info("{} driver initialized successfully", browser);
            return driver;

        } catch (Exception e) {
            logger.error("Failed to initialize {} driver", browser, e);
            throw new RuntimeException("Failed to initialize driver: " + browser, e);
        }
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException("Driver is not initialized. Call setDriver() first.");
        }
        return driver;
    }

    public void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                logger.warn("Error while quitting driver", e);
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
