package hooks;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import pages.BultenPage;
import pages.HomePage;
import pages.KuponPage;
import pages.PopulerBahislerPage;
import util.BrowserContext;
import util.DriverFactory;
import util.ExtentManager;

public class Hooks {

    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before
    public void setUp(Scenario scenario) {
        ctx.driverFactory = new DriverFactory();
        ctx.driver = ctx.driverFactory.setDriver(BrowserContext.get());
        ctx.bultenPage = new BultenPage(ctx.driver);
        ctx.homePage = new HomePage(ctx.driver);
        ctx.kuponPage = new KuponPage(ctx.driver);
        ctx.populerBahislerPage = new PopulerBahislerPage(ctx.driver);
        ExtentTest test = ExtentManager.getInstance().createTest(scenario.getName());
        ctx.extentTest = test;
        ExtentManager.setTest(test);
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed() && ctx.driver != null) {
            try {
                byte[] screenshot = ((TakesScreenshot) ctx.driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Failure Screenshot");

                String base64 = ((TakesScreenshot) ctx.driver).getScreenshotAs(OutputType.BASE64);
                ctx.extentTest.addScreenCaptureFromBase64String(base64, "Failure Screenshot");
                ctx.extentTest.log(Status.FAIL, "Senaryo başarısız: " + scenario.getName());
            } catch (Exception e) {
                ctx.extentTest.log(Status.WARNING, "Screenshot alınamadı: " + e.getMessage());
            }
        } else if (!scenario.isFailed()) {
            ctx.extentTest.log(Status.PASS, "Senaryo başarılı");
        }

        if (ctx.driverFactory != null) ctx.driverFactory.quitDriver();
        ExtentManager.removeTest();
    }

    @AfterAll
    public static void flushReports() {
        ExtentManager.flushReport();
    }
}
