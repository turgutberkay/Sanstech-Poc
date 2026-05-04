package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features  = "src/test/resources/features",
        glue      = {"hooks", "stepdefs"},
        plugin    = {
                "pretty",
                "html:target/cucumber-reports/cucumber-parallel.html",
                "json:target/cucumber-reports/cucumber-parallel.json"
        },
        monochrome = false,
        tags = "@All"
)
public class ChromeParallelRunner extends AbstractTestNGCucumberTests {

    @DataProvider(parallel = true)
    @Override
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
