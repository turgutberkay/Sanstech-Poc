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

public class KuponPage {

    private static final Logger logger = LoggerFactory.getLogger(KuponPage.class);

    private static final double STAKE     = 50.0;
    private static final double TOLERANCE = 0.02;

    private final ElementHelper helper;

    private static final By COUPON_PANEL       = By.cssSelector(".sticky.w-full");
    private static final By COUPON_COUNT_LABEL = By.cssSelector(".absolute.font-semibold");
    private static final By TOTAL_ODD_LABEL    = By.cssSelector(".flex.flex-col .font-medium.text-white");
    private static final By MAX_WIN_LABEL      = By.cssSelector(".whitespace-nowrap.font-bold");
    private static final By REMOVE_BUTTON      = By.cssSelector(".flex.flex-col.items-end .cursor-pointer");

    public KuponPage(WebDriver driver) {
        this.helper = new ElementHelper(driver);
    }

    public boolean isCouponVisible() {
        return helper.isElementVisible(COUPON_PANEL);
    }

    public int getCouponCount() {
        String text = helper.getText(COUPON_COUNT_LABEL);
        String numeric = text.replaceAll("[^0-9]", "");
        return numeric.isEmpty() ? 0 : Integer.parseInt(numeric);
    }

    public double getTotalOdd() {
        return OddParser.parse(helper.getText(TOTAL_ODD_LABEL));
    }

    public double getMaxWin() {
        return OddParser.parseCurrency(helper.getText(MAX_WIN_LABEL));
    }

    public void removeItem(int index) {
        List<WebElement> removeButtons = helper.findElements(REMOVE_BUTTON);
        if (index >= removeButtons.size()) {
            throw new IndexOutOfBoundsException("Remove button index " + index + " out of range (size=" + removeButtons.size() + ")");
        }
        removeButtons.get(index).click();
        logger.info("Removed coupon item at index {}", index);
    }

    public void assertCouponCount(int expected) {
        Assert.assertTrue(isCouponVisible(), "Kupon sidebar acilmadi");
        int actual = getCouponCount();
        Assert.assertEquals(actual, expected, "Kupon adedi beklenen=" + expected + " bulunan=" + actual);
    }

    public void assertTotalOddEquals(double expected) {
        double actual = getTotalOdd();
        Assert.assertEquals(actual, expected, TOLERANCE, "Toplam Oran beklenen=" + expected + " bulunan=" + actual);
    }

    public void assertTotalOddIsProduct(double... odds) {
        assertTotalOddEquals(OddParser.multiply(odds));
    }

    public void assertMaxWin(double expected, double tolerance) {
        double actual = getMaxWin();
        Assert.assertEquals(actual, expected, tolerance, "Maksimum kazanc beklenen=" + expected + " bulunan=" + actual);
    }

    public void assertMaxWinIsProductTimesStake(double odd1, double odd2, double odd3) {
        double totalOdd = OddParser.multiply(odd1, odd2, odd3);
        double expected = Math.round(totalOdd * STAKE * 100.0) / 100.0;
        assertMaxWin(expected, STAKE * TOLERANCE);
    }
}
