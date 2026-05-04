package util;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExtentManager {

    private static final Logger logger = LoggerFactory.getLogger(ExtentManager.class);

    private static volatile ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    public static ExtentReports getInstance() {
        if (extent == null) {
            synchronized (ExtentManager.class) {
                if (extent == null) {
                    createInstance();
                }
            }
        }
        return extent;
    }

    private static void createInstance() {
        String reportFolder = "test-output";
        String reportPath = reportFolder + "/ExtentReport.html";
        try {
            java.io.File folder = new java.io.File(reportFolder);
            if (folder.exists()) {
                java.io.File[] files = folder.listFiles();
                if (files != null) {
                    for (java.io.File file : files) {
                        file.delete();
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Could not clean test-output directory: {}", e.getMessage());
        }

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle("iddaa.com Test Raporu");
        sparkReporter.config().setReportName("iddaa.com QA Test Automation");
        sparkReporter.config().setTimeStampFormat("dd/MM/yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("Browser", ConfigManager.get("browser", "Chrome"));
        extent.setSystemInfo("Framework", "Selenium 4 + TestNG + Java 21");

        logger.info("Extent Reports initialized: {}", reportPath);
    }

    public static ExtentTest getTest() {
        return testThreadLocal.get();
    }

    public static void setTest(ExtentTest extentTest) {
        testThreadLocal.set(extentTest);
    }

    public static void removeTest() {
        testThreadLocal.remove();
    }

    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            logger.info("Extent report generated successfully");
        }
    }
}
