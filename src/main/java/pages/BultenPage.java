package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import util.ElementHelper;
import util.OddParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BultenPage {

    private static final Logger logger = LoggerFactory.getLogger(BultenPage.class);
    private final WebDriver driver;
    private final ElementHelper helper;

    private static final By MATCH_ROWS          = By.cssSelector("[data-comp='match-group-item']");
    private static final By TEAM_NAMES          = By.cssSelector(".i_tn__gfavJ");
    private static final By ODD_BUTTONS         = By.cssSelector(".o_oddm__lGnDb li");
    private static final By TYPE_TRIGGER        = By.cssSelector(".style_selectBox__mo_KX");
    private static final By GAME_TYPE_OPTIONS   = By.cssSelector("div[data-dropdown-visible='true'] i.not-italic");
    private static final By FILTERS             = By.cssSelector(".cursor-pointer.select-none");
    private static final By LEAGUE_OPTIONS      = By.cssSelector(".truncate.whitespace-nowrap");
    private static final By APPLY_FILTER        = By.cssSelector(".flex.cursor-pointer.justify-center.no-underline.items-start.bg-primary.text-white");
    private static final By DELETE_FILTER       = By.cssSelector("div[data-dropdown-visible='true'] button.bg-\\[\\#7a7a7a\\]");
    private static final By CLEAR_FILTER        = By.cssSelector("button[class*='bulletin-filter-reset']");
    private static final By ODD_COLUMN_HEADERS  = By.cssSelector("div[data-lmh] ul li");
    private static final By LEAGUE_HEADER       = By.cssSelector(".i_mh__xl9Jm");

    public BultenPage(WebDriver driver) {
        this.driver = driver;
        this.helper = new ElementHelper(driver);
    }

    public boolean isPageLoaded() {
        return ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete");
    }

    public void assertEitherPageLoaded(boolean otherPageLoaded) {
        Assert.assertTrue(isPageLoaded() || otherPageLoaded, "Sayfa yuklenmedi");
    }

    public void assertUrlContains(String fragment) {
        helper.assertUrlContains(fragment);
    }

    public List<WebElement> getMatchRows() {
        List<WebElement> rows = helper.waitForElementsOrEmpty(MATCH_ROWS);
        if (rows.isEmpty()) {
            logger.warn("MATCH_ROWS selector returned 0 elements. Dumping page source for diagnosis.");
            dumpPageSource();
        }
        return rows;
    }

    public void validateTeamNamesNotEmpty(List<WebElement> rows, int checkCount) {
        for (int i = 0; i < checkCount; i++) {
            Assert.assertFalse(getHomeTeamName(rows.get(i)).isBlank(), "Satir " + (i + 1) + ": ev sahibi bos");
            Assert.assertFalse(getAwayTeamName(rows.get(i)).isBlank(), "Satir " + (i + 1) + ": deplasman bos");
        }
    }

    public void validateFirstNMatchesHaveAtLeastOneNumericOdd(int number) {
        List<WebElement> rows = getMatchRows();
        int checkCount = Math.min(number, rows.size());
        for (int i = 0; i < checkCount; i++) {
            List<String> odds = getOddsInRow(rows.get(i));
            boolean hasValid = odds.stream().anyMatch(o -> o.matches("\\d+[.,]\\d+"));
            Assert.assertTrue(hasValid, "Satir " + (i + 1) + ": gecerli sayisal oran yok. Oranlar: " + odds);
        }
    }

    public List<String> collectInvalidOddWarnings(int checkCount, String val1, String val2) {
        List<WebElement> rows = getMatchRows();
        int limit = Math.min(checkCount, rows.size());
        List<String> warnings = new java.util.ArrayList<>();
        for (int i = 0; i < limit; i++) {
            for (String odd : getOddsInRow(rows.get(i))) {
                if (odd.equals(val1) || odd.equals(val2)) {
                    warnings.add("Satir " + (i + 1) + " - gecersiz oran: '" + odd + "'");
                }
            }
        }
        return warnings;
    }

    public int getMatchCount() {
        return getMatchRows().size();
    }

    public String getHomeTeamName(WebElement row) {
        List<WebElement> el = helper.findElementsWithin(row, TEAM_NAMES);
        return el.isEmpty() ? "" : el.get(0).getText().trim();
    }

    public String getAwayTeamName(WebElement row) {
        List<WebElement> el = helper.findElementsWithin(row, TEAM_NAMES);
        return el.size() > 1 ? el.get(1).getText().trim() : "";
    }

    public List<String> getOddsInRow(WebElement row) {
        return helper.findElementsWithin(row, ODD_BUTTONS)
                .stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
    }

    public List<String> getOddColumnHeaders() {
        return helper.waitForElementsOrEmpty(ODD_COLUMN_HEADERS).stream()
                .map(e -> e.getText().trim())
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    public List<WebElement> getLeagueHeaders() {
        return helper.waitForElementsOrEmpty(LEAGUE_HEADER);
    }

    public String getLeagueHeaderText() {
        List<WebElement> headers = getLeagueHeaders();
        if (headers.isEmpty()) return "";
        WebElement h = headers.get(0);
        String text = h.getText().trim();
        if (!text.isEmpty()) return text;
        List<WebElement> children = h.findElements(By.xpath(".//*"));
        for (WebElement child : children) {
            String ct = child.getText().trim();
            if (!ct.isEmpty()) return ct;
        }
        return "";
    }

    public void assertSingleLeagueHeader(String league) {
        Assert.assertEquals(getLeagueHeaders().size(), 1,
                "Sayfada tam olarak 1 lig basligi olmali, bulunan: " + getLeagueHeaders().size());
        String firstLine = getLeagueHeaderText().split("\n")[0].trim();
        Assert.assertTrue(firstLine.equalsIgnoreCase(league),
                "Lig basligi '" + league + "' ile eslesmıyor. Bulunan: '" + firstLine + "'");
    }

    public void openTypeDropdown(String dropdown) {
        helper.clickElementByText(TYPE_TRIGGER, dropdown);
        logger.info("Opened dropdown: {}", dropdown);
    }

    public void selectGameType(String gameTypeName) {
        helper.clickElementByText(GAME_TYPE_OPTIONS, gameTypeName);
        logger.info("Selected game type: {}", gameTypeName);
    }

    public void clickApplyFilter() {
        helper.clickElement(APPLY_FILTER);
        logger.info("Clicked apply filter button");
    }

    public void clickDeleteFilter() {
        helper.clickElement(DELETE_FILTER);
        logger.info("Clicked delete filter button");
    }

    public void searchAndClickFilter(String filterName) {
        List<WebElement> filters = helper.findElements(FILTERS);
        for (WebElement filter : filters) {
            if (filter.getText().contains(filterName)) {
                helper.clickElement(filter);
                logger.info("Selected filter: {}", filterName);
                break;
            }
        }
    }

    public void selectLeague(String leagueName) {
        List<WebElement> options = helper.findElements(LEAGUE_OPTIONS);
        for (WebElement option : options) {
            if (option.getText().contains(leagueName)) {
                helper.clickElement(option);
                logger.info("Selected league: {}", leagueName);
                return;
            }
        }
        throw new RuntimeException("Lig bulunamadi: " + leagueName);
    }

    public void clickClearFilter() {
        helper.clickElement(CLEAR_FILTER);
        logger.info("Clicked clear filter button");
    }

    public String[] getOddsTextsForRow(int rowIndex) {
        List<WebElement> rows = getMatchRows();
        if (rows.isEmpty()) throw new RuntimeException("No match rows found on bulletin page");
        if (rowIndex >= rows.size()) throw new IndexOutOfBoundsException(
                "rowIndex=" + rowIndex + " but only " + rows.size() + " rows found");
        return getOddsInRow(rows.get(rowIndex)).toArray(new String[0]);
    }

    public void clickOddInRow(int rowIndex, int oddIndex) {
        List<WebElement> rows = getMatchRows();
        List<WebElement> odds = helper.findElementsWithin(rows.get(rowIndex), ODD_BUTTONS);
        helper.clickElement(odds.get(oddIndex));
        logger.info("Clicked odd [row={}, oddIndex={}]", rowIndex, oddIndex);
    }

    public double clickMs1OddAndReturn(int rowIndex) {
        String[] odds = getOddsTextsForRow(rowIndex);
        double odd = OddParser.parse(odds[0]);
        clickOddInRow(rowIndex, 0);
        return odd;
    }

    public double clickMs2OddAndReturn(int rowIndex) {
        String[] odds = getOddsTextsForRow(rowIndex);
        double odd = OddParser.parse(odds[2]);
        clickOddInRow(rowIndex, 2);
        return odd;
    }

    public double clickMsXOddAndReturn(int rowIndex) {
        String[] odds = getOddsTextsForRow(rowIndex);
        double odd = OddParser.parse(odds[1]);
        clickOddInRow(rowIndex, 1);
        return odd;
    }

    public void assertMatchCountGreaterThan(int min) {
        int count = getMatchCount();
        Assert.assertTrue(count > min, "Mac sayisi " + min + "'den az: " + count);
    }

    public void assertFirstNTeamNamesNotEmpty(int n) {
        List<WebElement> rows = getMatchRows();
        int checkCount = Math.min(n, rows.size());
        validateTeamNamesNotEmpty(rows, checkCount);
    }

    public void assertOnlyAltUstColumns() {
        List<String> headers = getOddColumnHeaders();
        List<String> allowed = Arrays.asList("Alt", "Üst", "0-1 gol", "2-3 gol", "4-5 gol", "6+ gol", "Toplam Gol");
        Assert.assertFalse(headers.isEmpty(), "Hic oran sutunu bulunamadi");
        for (String header : headers) {
            Assert.assertTrue(allowed.contains(header),
                    "Izin verilmeyen sutun bulundu: '" + header + "'. Izin verilenler: " + allowed);
        }
    }

    public void assertMatchCountAtLeast(int min) {
        int count = getMatchCount();
        Assert.assertTrue(count >= min,
                "Temizle sonrasi mac sayisi azaldi. Beklenen en az: " + min + ", bulunan: " + count);
    }

    private void dumpPageSource() {
        try {
            java.nio.file.Path dir = Paths.get("target/debug");
            Files.createDirectories(dir);
            String filename = "page-source-" + System.currentTimeMillis() + ".html";
            Files.write(dir.resolve(filename), driver.getPageSource().getBytes(StandardCharsets.UTF_8));
            logger.info("Page source written to target/debug/{}", filename);
        } catch (IOException e) {
            logger.warn("Could not write page source dump", e);
        }
    }
}
