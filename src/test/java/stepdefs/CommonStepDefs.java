package stepdefs;

import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import util.ConfigManager;

public class CommonStepDefs {

    private final ScenarioContext ctx;

    public CommonStepDefs(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("iddaa.com bulten sayfasina gidilir")
    public void goToBultenPage() {
        ctx.driver.get(ConfigManager.get("base.url") + "/program/futbol");
        ctx.extentTest.log(Status.INFO, "Bulten sayfasina gidildi");
    }

    @Given("iddaa.com populer bahisler sayfasina gidilir")
    public void goToPopularBetPage() {
        ctx.driver.get(ConfigManager.get("base.url") + "/populer-bahisler/futbol");
        ctx.extentTest.log(Status.INFO, "Populer Bahisler sayfasina gidildi");
    }

    @Given("iddaa.com ana sayfasına gidildi")
    public void goToHomePage() {
        ctx.driver.get(ConfigManager.get("base.url"));
        ctx.extentTest.log(Status.INFO, "Ana sayfaya gidildi");
    }

    @When("cookie pop-up kapatilir")
    public void closeCookiePopup() {
        ctx.homePage.getPopup();
        ctx.homePage.acceptPopup();
        ctx.extentTest.log(Status.INFO, "Cookie popup kabul edildi");
    }

    @Then("sayfanin basariyla yuklendigi gorulur")
    public void verifyPageLoaded() {
        ctx.bultenPage.assertEitherPageLoaded(ctx.populerBahislerPage.isPageLoaded());
        ctx.extentTest.log(Status.PASS, "Sayfa basariyla yuklendi ✓");
    }

    @Then("mevcut URL {string} ifadesini icerdigi gorulur")
    public void verifyUrlContains(String fragment) {
        ctx.bultenPage.assertUrlContains(fragment);
        ctx.extentTest.log(Status.PASS, "URL '" + fragment + "' ifadesini iceriyor ✓");
    }
}
