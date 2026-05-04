package stepdefs;

import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class MenuStepDefs {

    private final ScenarioContext ctx;

    public MenuStepDefs(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Then("{string} nav linki gorunur ve tiklanabilir oldugu dogrulanir")
    public void verifyNavLinkVisibleAndClickable(String linkText) {
        ctx.homePage.assertNavLinkVisibleAndClickable(linkText);
        ctx.extentTest.log(Status.PASS, "Nav link OK: " + linkText + " ✓");
    }

    @When("{string} nav linkine tiklanir")
    public void clickNavLink(String linkText) {
        ctx.homePage.clickNavLink(linkText);
        ctx.extentTest.log(Status.INFO, "Nav link tiklandi: " + linkText);
    }

    @Then("Tumunu Gor butonu gorunur ve tiklanabilir olmalidir")
    public void verifyButtonVisibleAndClickable() {
        ctx.homePage.assertShowAllPopularBetsVisible();
        ctx.extentTest.log(Status.PASS, "Tumunu Gor butonu visible ✓");
    }

    @When("Tumunu Gor butonuna tiklanir")
    public void clickShowAllButton() {
        ctx.homePage.clickShowAllPopularBets();
        ctx.extentTest.log(Status.INFO, "Tumunu Gor butonuna tiklandi");
    }

    @Then("{string} karti Canli ve Bulten section'inda gorunur olmalidir")
    public void verifySportCardVisible(String sportName) {
        ctx.homePage.assertSportCardVisible(sportName);
        ctx.extentTest.log(Status.PASS, "'" + sportName + "' karti render edildi ✓");
    }
}
