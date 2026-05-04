package context;

import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import pages.BultenPage;
import pages.HomePage;
import pages.KuponPage;
import pages.PopulerBahislerPage;
import util.DriverFactory;

public class ScenarioContext {

    // Altyapı
    public DriverFactory driverFactory;
    public WebDriver driver;
    public ExtentTest extentTest;
    public BultenPage bultenPage;
    public HomePage homePage;
    public KuponPage kuponPage;
    public PopulerBahislerPage populerBahislerPage;
    public int matchCountAfterFilter;
    public double odd1;
    public double odd2;
    public double odd3;
}
