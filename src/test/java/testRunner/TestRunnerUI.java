package testRunner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = {"src/test/resources/features"},
        glue = {"stepDefinitions"},
        tags = "@Branch100",
        plugin = {
                "pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "rerun:testData/rerun.txt"
        },
        monochrome = true
)
public class TestRunnerUI {

    private static final Logger logger = LoggerFactory.getLogger(TestRunnerUI.class);

    // Test execution start time
    private static long startTime;

    @BeforeClass
    public static void setUp() {
        startTime = System.currentTimeMillis();
        logger.info("========================================================");
        logger.info("           STARTING TEST EXECUTION                      ");
        logger.info("========================================================");
        logger.info("Test Runner: TestRunnerUI");
        logger.info("Tags: @Branch2");
        logger.info("Features Path: src/test/resources/features");
        logger.info("Step Definitions Package: stepDefinitions");
        logger.info("Start Time: {}", new java.util.Date());
        logger.info("========================================================");
    }


    @AfterClass
    public static void tearDown() {
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        logger.info("========================================================");
        logger.info("           TEST EXECUTION COMPLETED                     ");
        logger.info("========================================================");
        logger.info("End Time: {}", new java.util.Date());
        logger.info("Total Execution Time: {} ms ({} seconds)",
                executionTime, (executionTime / 1000));
        logger.info("========================================================");
        logger.info("Reports Location:");
        logger.info("  - Extent Report: ./ExtentReports-Verbose/");
        logger.info("  - Rerun File: ./testData/rerun.txt");
        logger.info("========================================================");
    }
}