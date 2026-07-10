package com.ditto.automation.base;

import com.ditto.automation.pages.DittoFlowPage;
import com.ditto.automation.utils.ExcelDataReader;
import com.ditto.automation.utils.ExcelReportGenerator;
import com.ditto.automation.utils.TestDataModel;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.time.Duration;

public class BaseTest {

    protected static WebDriver driver;
    protected static DittoFlowPage flowPage;
    protected static TestDataModel testData;

    // Adjust this if you place TestData.xlsx elsewhere
    protected static final String TEST_DATA_PATH = "testdata" + File.separator + "TestData.xlsx";
    protected static final String TEST_DATA_SHEET = "TestData";
    protected static final String REPORT_OUTPUT_PATH = "reports" + File.separator + "Ditto_Execution_Report.xlsx";

    @BeforeSuite(alwaysRun = true)
    public void setUp() {
        ExcelReportGenerator.setRunStartTime(ExcelReportGenerator.now());

        System.out.println("----------------------------------------------------------------");
        System.out.println("Current working directory   : " + new File("").getAbsolutePath());
        System.out.println("Resolved TestData.xlsx path : " + new File(TEST_DATA_PATH).getAbsolutePath());
        System.out.println("Resolved report output path : " + new File(REPORT_OUTPUT_PATH).getAbsolutePath());
        System.out.println("----------------------------------------------------------------");

        // Load test data
        testData = ExcelDataReader.readFirstRecord(TEST_DATA_PATH, TEST_DATA_SHEET);
        System.out.println("Loaded test data: " + testData);

        // Setup ChromeDriver (auto-managed, no manual driver binary needed)
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        // Uncomment below to run headless in CI environments:
        // options.addArguments("--headless=new");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();

        flowPage = new DittoFlowPage(driver);
    }

    /** Exposed so TestResultListener can capture screenshots on any test outcome. */
    public static WebDriver getDriver() {
        return driver;
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        ExcelReportGenerator.setRunEndTime(ExcelReportGenerator.now());

        if (driver != null) {
            driver.quit();
        }

        // Generate the final Excel execution report capturing every method run
        new File("reports").mkdirs();
        ExcelReportGenerator.generateReport(REPORT_OUTPUT_PATH);
    }
}
