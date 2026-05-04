package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import util.ElementHelper;
import util.OddParser;

import java.util.List;
import java.util.stream.Collectors;

public class PopulerBahislerPage {

    private static final Logger logger = LoggerFactory.getLogger(PopulerBahislerPage.class);

    private final ElementHelper helper;

    private static final By PAGE_READY     = By.cssSelector("ul[class*='flex-col']");
    private static final By BET_ITEMS      = By.cssSelector(".flex.justify-between.pl-5");
    private static final By ALL_ODD_VALUES = By.cssSelector(".text-center.text-xs.leading-none");
    private static final By MATCH_NAME     = By.cssSelector("div.font-bold.leading-tight");
    private static final By ODD_VALUE      = By.cssSelector("span.font-bold.text-black");

    public PopulerBahislerPage(WebDriver driver) {
        this.helper = new ElementHelper(driver);
    }

    public boolean isPageLoaded() {
        return helper.isElementVisible(PAGE_READY);
    }

    public int getBetCount() {
        return helper.getElementCount(BET_ITEMS);
    }

    public void assertBetCountAtLeast(int min) {
        int count = getBetCount();
        Assert.assertTrue(count >= min, "Bahis ogesi sayisi " + min + "'den az: " + count);
    }

    public void assertBetCountAtMost(int max) {
        int count = getBetCount();
        Assert.assertTrue(count <= max, "Oge sayisi " + max + " limitini asti: " + count);
    }

    public void assertAllMatchNamesPresent() {
        List<WebElement> rows = helper.findElements(BET_ITEMS);
        for (int i = 0; i < rows.size(); i++) {
            List<WebElement> nameEls = helper.findElementsWithin(rows.get(i), MATCH_NAME);
            String name = nameEls.isEmpty() ? "" : getText(nameEls.get(0));
            Assert.assertFalse(name.isBlank(), "Sira " + (i + 1) + ": mac adi bos");
        }
    }

    public void assertAllOddsGreaterThan(double minOdd) {
        List<Double> odds = getAllOddValues();
        for (int i = 0; i < odds.size(); i++) {
            double odd = odds.get(i);
            Assert.assertTrue(odd > minOdd, "Sira " + (i + 1) + ": oran <= " + minOdd + " (bulunan: " + odd + ")");
        }
    }

    public List<Double> getAllOddValues() {
        List<Double> odds = helper.findElements(ALL_ODD_VALUES).stream()
                .map(e -> OddParser.parse(getText(e)))
                .collect(Collectors.toList());
        logger.info("Fetched {} odd values", odds.size());
        return odds;
    }

    public String buildBetItemsTable() {
        List<WebElement> rows = helper.findElements(BET_ITEMS);
        StringBuilder sb = new StringBuilder("<pre>");
        sb.append(String.format("%-5s | %-45s | %-5s%n", "Sira", "Mac Adi", "Oran"));
        sb.append("=".repeat(60)).append("\n");
        for (int i = 0; i < rows.size(); i++) {
            List<WebElement> nameEls = helper.findElementsWithin(rows.get(i), MATCH_NAME);
            List<WebElement> oddEls  = helper.findElementsWithin(rows.get(i), ODD_VALUE);
            String matchName = nameEls.isEmpty() ? "" : getText(nameEls.get(0));
            double odd = oddEls.isEmpty() ? 0.0 : OddParser.parse(getText(oddEls.get(0)));
            if (matchName.length() > 42) matchName = matchName.substring(0, 42) + "...";
            sb.append(String.format("%-5d | %-45s | %-5.2f%n", i + 1, matchName, odd));
        }
        sb.append("</pre>");
        return sb.toString();
    }

    private String getText(WebElement el) {
        String text = el.getAttribute("innerText").trim();
        return text.isEmpty() ? el.getText().trim() : text;
    }
}
