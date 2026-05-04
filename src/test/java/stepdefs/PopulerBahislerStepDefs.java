package stepdefs;

import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;


public class PopulerBahislerStepDefs {

    private final ScenarioContext ctx;

    public PopulerBahislerStepDefs(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Then("en az {int} bahis ogesi listelenmis oldugu gorulur")
    public void hasAtLeastNBetItems(int min) {
        ctx.populerBahislerPage.assertBetCountAtLeast(min);
        ctx.extentTest.log(Status.PASS, "Bahis ogesi sayisi en az " + min + " ✓");
    }

    @And("en cok {int} bahis ogesi listelenmis oldugu gorulur")
    public void hasAtMostNBetItems(int max) {
        ctx.populerBahislerPage.assertBetCountAtMost(max);
        ctx.extentTest.log(Status.PASS, "Bahis ogesi sayisi <= " + max + " ✓");
    }

    @And("her bahis ogesinde mac adi mevcut oldugu gorulur")
    public void verifyAllBetItemsHaveMatchName() {
        ctx.populerBahislerPage.assertAllMatchNamesPresent();
        ctx.extentTest.log(Status.PASS, "Tum ogelerde mac adi mevcut ✓");
    }

    @And("her bahis ogesinde oran {double}'dan buyuk oldugu gorulur")
    public void verifyAllOddsGreaterThan(double minOdd) {
        ctx.populerBahislerPage.assertAllOddsGreaterThan(minOdd);
        ctx.extentTest.log(Status.PASS, "Tum oranlar " + minOdd + "'dan buyuk ✓");
    }

    @When("bahis listesi tablo formatinda loglanir")
    public void logBetItemsAsTable() {
        ctx.extentTest.log(Status.INFO, ctx.populerBahislerPage.buildBetItemsTable());
    }
}
