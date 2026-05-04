package stepdefs;

import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

public class BultenStepDefs {

    private final ScenarioContext ctx;

    public BultenStepDefs(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Then("listelenen mac sayisinin {int} den fazla oldugu gorulur")
    public void verifyMatchCountGreaterThan(int number) {
        ctx.bultenPage.assertMatchCountGreaterThan(number);
        ctx.extentTest.log(Status.PASS, "Mac sayisi " + number + "'den fazla ✓");
    }

    @Then("ilk {int} mac icin takim isimlerinin bos olmadigi gorulur")
    public void verifyFirstNMatchTeamNamesNotEmpty(int number) {
        ctx.bultenPage.assertFirstNTeamNamesNotEmpty(number);
        ctx.extentTest.log(Status.PASS, "Ilk " + number + " mac takim isimleri dolu ✓");
    }

    @And("ilk {int} mac icin en az 1 sayisal oran gorunur oldugu gorulur")
    public void verifyAtLeastOneNumericOddForFirstNMatches(int number) {
        ctx.bultenPage.validateFirstNMatchesHaveAtLeastOneNumericOdd(number);
        ctx.extentTest.log(Status.PASS, "Ilk " + number + " mac icin oranlar dogrulandi ✓");
    }

    @And("ilk {int} mac icin gecersiz oran degerleri {string} veya {string} ise loglandigi ve fail etmedigi gorulur")
    public void logInvalidOddsForFirstNMatches(int n, String val1, String val2) {
        List<String> warnings = ctx.bultenPage.collectInvalidOddWarnings(n, val1, val2);
        for (String w : warnings) {
            ctx.extentTest.log(Status.WARNING, w);
        }
    }

    @When("{string} dropdownindan {string} secilir")
    public void selectFromDropdown(String dropdown, String value) {
        ctx.bultenPage.openTypeDropdown(dropdown);
        ctx.bultenPage.selectGameType(value);
        ctx.extentTest.log(Status.INFO, dropdown + " -> " + value + " secildi");
    }

    @And("filtrele butonuna basilir")
    public void clickApplyFilter() {
        ctx.bultenPage.clickApplyFilter();
        ctx.extentTest.log(Status.INFO, "Filtrele butonuna basildi");
    }

    @Then("oran sutunlari yalnizca Alt Ust turune ait degerleri icerdigi gorulur")
    public void verifyOnlyAltUstColumns() {
        ctx.bultenPage.assertOnlyAltUstColumns();
        ctx.extentTest.log(Status.PASS, "Alt Ust sutunlari dogrulandi ✓");
    }

    @When("{string} filtresinden {string} secilir")
    public void selectFromFilter(String filterName, String value) {
        ctx.bultenPage.searchAndClickFilter(filterName);
        ctx.bultenPage.selectLeague(value);
        ctx.extentTest.log(Status.INFO, filterName + " -> " + value + " secildi");
    }

    @When("{string} filtresi temizlenir")
    public void clearFilter(String filterName) {
        ctx.bultenPage.searchAndClickFilter(filterName);
        ctx.bultenPage.clickDeleteFilter();
        ctx.extentTest.log(Status.INFO, filterName + " filtresi temizlendi");
    }

    @Then("tüm satirlar {string} ligini icerdigi gorulur")
    public void verifyLeagueHeader(String league) {
        ctx.bultenPage.assertSingleLeagueHeader(league);
        ctx.extentTest.log(Status.PASS, "Lig basligi dogrulandi: '" + league + "' ✓");
    }

    @And("mevcut mac sayisi kaydedilir")
    public void saveCurrentMatchCount() {
        ctx.matchCountAfterFilter = ctx.bultenPage.getMatchCount();
        ctx.extentTest.log(Status.INFO, "Filtre sonrasi mac sayisi: " + ctx.matchCountAfterFilter);
    }

    @When("temizle butonuna basılır")
    public void clickClearFilter() {
        ctx.bultenPage.clickClearFilter();
        ctx.extentTest.log(Status.INFO, "Temizle butonuna basildi");
    }

    @Then("mac sayisi filtre oncesi degere esit veya daha fazla oldugu gorulur")
    public void verifyMatchCountRestoredAfterClear() {
        ctx.bultenPage.assertMatchCountAtLeast(ctx.matchCountAfterFilter);
        ctx.extentTest.log(Status.PASS, "Mac sayisi filtre oncesi degere esit veya daha fazla ✓");
    }
}
