package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import util.BrowserContext;

@CucumberOptions(
        features  = "src/test/resources/features",
        glue      = {"hooks", "stepdefs"},
        plugin    = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = false,
        tags = "@All"
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Parameters("browser")
    @BeforeTest
    public void configureBrowser(@Optional("Chrome") String browser) {
        BrowserContext.set(browser);
    }

    @DataProvider(parallel = false)
    @Override
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
