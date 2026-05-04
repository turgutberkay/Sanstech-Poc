package util;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class ElementHelper {

    private static final Logger logger = LoggerFactory.getLogger(ElementHelper.class);

    private final WebDriver driver;
    private final Actions action;
    private final WebDriverWait wait;

    public ElementHelper(WebDriver driver) {
        this.driver = driver;
        this.action = new Actions(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void scrollToElement(By key) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(key));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
    }

    public WebElement findElement(By key) {
        try {
            scrollToElement(key);
            return wait.until(ExpectedConditions.presenceOfElementLocated(key));
        } catch (Exception e) {
            logger.error("Element not found: {}", key, e);
            throw new RuntimeException("Element not found: " + key, e);
        }
    }

    public List<WebElement> findElements(By key) {
        findElement(key);
        try {
            return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(key));
        } catch (Exception e) {
            logger.error("Elements not found: {}", key, e);
            throw new RuntimeException("Elements not found: " + key, e);
        }
    }

    public List<WebElement> findElementsWithin(WebElement parent, By key) {
        return parent.findElements(key);
    }

    public void clickElement(By key) {
        scrollToElement(key);
        wait.until(ExpectedConditions.elementToBeClickable(key)).click();
    }

    public void clickElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    public void clickElementByText(By key, String text) {
        List<WebElement> elements = findElements(key);
        boolean found = elements.stream()
                .filter(e -> e.getText().trim().equals(text))
                .findFirst()
                .map(e -> { e.click(); return true; })
                .orElse(false);

        if (!found) {
            logger.error("Element with text '{}' not found", text);
        }
        if (!found) throw new NoSuchElementException("Element with text not found: " + text);
    }

    public WebElement getElementByText(By key, String text) {
        return findElements(key).stream()
                .filter(e -> e.getText().trim().equals(text))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Element with text not found: " + text));
    }

    public boolean isElementVisible(By key) {
        try {
            return driver.findElement(key).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isElementClickable(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getText(By key) {
        return findElement(key).getText().trim();
    }

    public void assertUrlContains(String fragment) {
        String currentUrl = driver.getCurrentUrl();
        if (!currentUrl.contains(fragment)) {
            throw new AssertionError("URL '" + fragment + "' icermiyor. Mevcut URL: " + currentUrl);
        }
    }

    public int getElementCount(By key) {
        return findElements(key).size();
    }

    public List<WebElement> waitForElementsOrEmpty(By key) {
        try {
            wait.until(d -> !d.findElements(key).isEmpty());
        } catch (Exception ignored) {
        }
        return findElements(key);
    }

}
