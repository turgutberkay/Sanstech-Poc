package stepdefs;

import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class KuponStepDefs {

    private final ScenarioContext ctx;

    public KuponStepDefs(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("birinci macin MS 1 oranina tiklanir")
    public void clickFirstMatchMs1Odd() {
        ctx.odd1 = ctx.bultenPage.clickMs1OddAndReturn(0);
        ctx.extentTest.log(Status.INFO, "Mac 1 MS1 secildi - oran: " + ctx.odd1);
    }

    @When("ikinci macin MS 2 oranina tiklanir")
    public void clickSecondMatchMs2Odd() {
        ctx.odd2 = ctx.bultenPage.clickMs2OddAndReturn(1);
        ctx.extentTest.log(Status.INFO, "Mac 2 MS2 secildi - oran: " + ctx.odd2);
    }

    @When("ucuncu macin MS X oranina tiklanir")
    public void clickThirdMatchMsXOdd() {
        ctx.odd3 = ctx.bultenPage.clickMsXOddAndReturn(2);
        ctx.extentTest.log(Status.INFO, "Mac 3 MSX secildi - oran: " + ctx.odd3);
    }

    @When("kupondan ikinci secim kaldirilir")
    public void removeSecondCouponItem() {
        ctx.kuponPage.removeItem(1);
        ctx.extentTest.log(Status.INFO, "Kuponden 2. secim kaldirildi");
    }

    @Then("kupon adedi {int} oldugu gorulur")
    public void verifyCouponCount(int expected) {
        ctx.kuponPage.assertCouponCount(expected);
        ctx.extentTest.log(Status.PASS, "Kupon Adedi: " + expected + " ✓");
    }

    @And("toplam oran secilen MS 1 oranina esit oldugu gorulur")
    public void verifyTotalOddEqualsMs1() {
        ctx.kuponPage.assertTotalOddEquals(ctx.odd1);
        ctx.extentTest.log(Status.PASS, "Toplam Oran = " + ctx.odd1 + " ✓");
    }

    @And("toplam oran oran1 ile oran2 carpimina esit oldugu gorulur")
    public void verifyTotalOddIsProductOfOdd1AndOdd2() {
        ctx.kuponPage.assertTotalOddIsProduct(ctx.odd1, ctx.odd2);
        ctx.extentTest.log(Status.PASS, ctx.odd1 + "x" + ctx.odd2 + " carpimi ✓");
    }

    @And("toplam oran oran1 ile oran2 ve oran3 carpimina esit oldugu gorulur")
    public void verifyTotalOddIsProductOfAllThreeOdds() {
        ctx.kuponPage.assertTotalOddIsProduct(ctx.odd1, ctx.odd2, ctx.odd3);
        ctx.extentTest.log(Status.PASS, ctx.odd1 + "x" + ctx.odd2 + "x" + ctx.odd3 + " carpimi ✓");
    }

    @And("maksimum kazanc toplam oran carpi 50 TL degerine esit oldugu gorulur")
    public void verifyMaxWinIsProductTimesStake() {
        ctx.kuponPage.assertMaxWinIsProductTimesStake(ctx.odd1, ctx.odd2, ctx.odd3);
        ctx.extentTest.log(Status.PASS, "Maksimum Kazanc dogrulandi ✓");
    }

    @And("toplam oran oran1 ile oran3 carpimina esit oldugu gorulur")
    public void verifyTotalOddIsProductOfOdd1AndOdd3() {
        ctx.kuponPage.assertTotalOddIsProduct(ctx.odd1, ctx.odd3);
        ctx.extentTest.log(Status.PASS, ctx.odd1 + "x" + ctx.odd3 + " carpimi ✓");
    }
}
