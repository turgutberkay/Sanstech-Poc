package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import util.ElementHelper;

import java.util.List;

public class HomePage {

    private static final Logger logger = LoggerFactory.getLogger(HomePage.class);

    private final ElementHelper helper;
    private final WebDriver driver;

    private static final By NAV_LINKS          = By.cssSelector(".text-xs.transition-all");
    private static final By SHOW_ALL_BUTTON    = By.cssSelector(".flex.h-7.justify-center.text-primary");
    private static final By LIVE_SECTION_CARDS = By.cssSelector("a.m_bmlink__imRhO");
    private static final By SCROLL_RIGHT       = By.cssSelector("span[data-name='right']");
    private static final By POPUP_CONTAINER      = By.id("onetrust-group-container");
    private static final By ACCEPT_POPUP_CONTAINER      = By.id("onetrust-accept-btn-handler");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.helper = new ElementHelper(driver);
    }

    public boolean isNavLinkVisible(String linkText) {
        try {
            WebElement el = helper.getElementByText(NAV_LINKS, linkText);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNavLinkClickable(String linkText) {
        try {
            WebElement el = helper.getElementByText(NAV_LINKS, linkText);
            return helper.isElementClickable(el);
        } catch (Exception e) {
            return false;
        }
    }

    public void getPopup() {
        helper.isElementVisible(POPUP_CONTAINER);
    }

    public void acceptPopup() {
        helper.clickElement(ACCEPT_POPUP_CONTAINER);
    }

    public void clickNavLink(String linkText) {
        logger.info("Clicking nav link: {}", linkText);
        helper.clickElementByText(NAV_LINKS, linkText);
    }


    public boolean isShowAllPopularBetsVisible() {
        return helper.isElementVisible(SHOW_ALL_BUTTON);
    }

    public void clickShowAllPopularBets() {
        helper.clickElement(SHOW_ALL_BUTTON);
        logger.info("Clicked Tümünü Gör button in Popüler Bahisler section");
    }

    public boolean isSportCardVisible(String sportName) {
        try {
            List<WebElement> cards = helper.findElements(LIVE_SECTION_CARDS);
            boolean isFound = cards.stream()
                    .anyMatch(c -> c.getText().toUpperCase().contains(sportName.toUpperCase()) && c.isDisplayed());

            if (!isFound && helper.isElementVisible(SCROLL_RIGHT)) {
                helper.clickElement(SCROLL_RIGHT);
                Thread.sleep(2000);
                cards = helper.findElements(LIVE_SECTION_CARDS);
                isFound = cards.stream()
                        .anyMatch(c -> c.getText().toUpperCase().contains(sportName.toUpperCase()) && c.isDisplayed());
            }
            return isFound;
        } catch (Exception e) {
            return false;
        }
    }

    public void assertNavLinkVisibleAndClickable(String linkText) {
        Assert.assertTrue(isNavLinkVisible(linkText), "Nav link gorunur degil: " + linkText);
        Assert.assertTrue(isNavLinkClickable(linkText), "Nav link tiklanamaz: " + linkText);
    }

    public void assertShowAllPopularBetsVisible() {Assert.assertTrue(isShowAllPopularBetsVisible(), "Tümünü Gör butonu gorunur degil");}

    public void assertSportCardVisible(String sportName) {Assert.assertTrue(isSportCardVisible(sportName), "'" + sportName + "' karti gorunur degil");}
}
