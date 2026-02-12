package stepDefinitions;

//import DataBase.MongoDB;
import DriverFactory.WebDriverFactory;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;
import utilities.ConfigReader;
import utilities.ExtentReader;
import utilities.MailReader;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class ApplicationHooks extends WebDriverFactory {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationHooks.class);

    // Date format constants
    private static final String DATE_FORMAT_PATTERN = "MM-dd-yyyy";
    private static final String DATE_TIME_FORMAT_PATTERN = "MM-dd-yyyy-HH-mm-ss";

    // Directory constants
    private static final String REPORTS_DIRECTORY = "Reports";
    private static final String SCREENSHOTS_DIRECTORY = "Screenshots";
    private static final String EXTENT_REPORTS_DIRECTORY = "./ExtentReports-Verbose/AutomationReport-";

    // File extension constants
    private static final String HTML_EXTENSION = ".html";
    private static final String JPG_EXTENSION = ".jpg";
    private static final String IMAGE_FORMAT = "jpg";
    private static final String IMAGE_PNG_TYPE = "image/png";

    // Report file names
    private static final String AUTOMATION_REPORT_NAME = "/Automation-Report";

    // Configuration constants
    private static final long NUM_DAYS_TO_KEEP_FILES = 1;
    private static final int VIEWPORT_PASTING_SCROLL_TIMEOUT = 1000;
    private static final long MILLISECONDS_IN_DAY = 24 * 60 * 60 * 1000L;

    public static ExtentTest test;
    public static ExtentReports extent = new ExtentReports();
    public static MailReader mailReader = new MailReader();
    public static ExtentSparkReporter spark;
    private WebDriverFactory driverFactory;
    private ConfigReader configReader;
    private ExtentReader extentReader;
    public static Scenario scenario;
    public static String scenarioName;
    public static Properties properties;

//    public static MongoDB db = new MongoDB();

    /**
     * Initialization hook that runs before each scenario
     * Sets up extent reports, configuration, and cleans up old files
     * @param scenario Current Cucumber scenario
     * @throws IOException if initialization fails
     */
    @Before(order = 0)
    public void initialization(Scenario scenario) throws IOException {
        logger.info("========== Starting Test Initialization ==========");
        logger.info("Initializing scenario: {}", scenario.getName());

        try {
            this.scenario = scenario;
            initializeExtentReporter();
            initializeConfiguration();
            initializeDriverFactory();
            setupExtentTest();
            cleanupOldFiles();
            scenarioName = scenario.getSourceTagNames().toString().trim();

            logger.info("Test initialization completed successfully for scenario: {}", scenario.getName());
        } catch (Exception e) {
            logger.error("Failed to initialize test for scenario: {} - Error: {}", scenario.getName(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Initializes Extent Reporter with spark reporter
     */
    private void initializeExtentReporter() {
        String reportPath = EXTENT_REPORTS_DIRECTORY + dateFormat() + AUTOMATION_REPORT_NAME + HTML_EXTENSION;
        spark = new ExtentSparkReporter(reportPath);
        extent.attachReporter(spark);
        logger.info("Extent Reporter initialized with path: {}", reportPath);
    }

    /**
     * Initializes configuration reader and extent reader
     * @throws IOException if configuration loading fails
     */
    private void initializeConfiguration() throws IOException {
        configReader = new ConfigReader();
        extentReader = new ExtentReader();
        properties = configReader.init_Prop();
        logger.info("Configuration initialized successfully");
    }

    /**
     * Initializes WebDriver factory
     */
    private void initializeDriverFactory() {
        driverFactory = new WebDriverFactory();
        logger.info("WebDriver factory initialized");
    }

    /**
     * Sets up Extent Test instance for current scenario
     */
    private void setupExtentTest() throws IOException {
        test = extent.createTest(scenarioName());
        extentReader.updateExtentPropertiesValue("basefolder.name", "Reports/reports-" + dateFormat() + "/reports");
        logger.info("Extent Test created for scenario: {}", scenarioName());
    }

    /**
     * Cleans up old report and screenshot files
     */
    private void cleanupOldFiles() {
        deleteFiles(REPORTS_DIRECTORY);
        deleteFiles(SCREENSHOTS_DIRECTORY);
        logger.info("Old files cleanup completed");
    }

    /**
     * Browser launch hook for scenarios tagged with @Browser
     * Initializes WebDriver with configured browser
     * @throws IOException if browser launch fails
     */
    @Before("@Browser")
    public void launchBrowser() throws IOException {
        logger.info("Launching browser for test execution");

        try {
            if (driver != null) {
                logger.info("Existing driver found, quitting previous session");
                driver.quit();
            }

            String browserType = configReader.getBrowserConfiguration();
            driver = driverFactory.init_driver(browserType);
            logger.info("Browser launched successfully: {}", browserType);
        } catch (Exception e) {
            logger.error("Failed to launch browser: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * After hook to flush extent reports
     * Runs after each scenario with order 0 (runs last)
     */
    @After(order = 0)
    public void setExtent() {
        logger.info("Flushing Extent Reports");
        try {
            extent.flush();
            logger.info("Extent Reports flushed successfully");
        } catch (Exception e) {
            logger.error("Failed to flush Extent Reports: {}", e.getMessage(), e);
        }
    }

    /**
     * After hook to capture screenshot on failure and attach to report
     * Runs with order 2 (runs before order 1 and 0)
     * @param scenario Current Cucumber scenario
     */
    @After(order = 2)
    public void tearDown(Scenario scenario) {
        logger.info("Executing tearDown for scenario: {}", scenario.getName());

        if (scenario.isFailed()) {
            logger.warn("Scenario failed: {}. Capturing screenshot for report attachment", scenario.getName());

            try {
                String screenshotName = sanitizeFileName(scenario.getName());
                byte[] sourcePath = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(sourcePath, IMAGE_PNG_TYPE, screenshotName);
                logger.info("Screenshot attached to scenario report: {}", screenshotName);
            } catch (Exception e) {
                logger.error("Failed to capture/attach screenshot for scenario: {} - Error: {}",
                        scenario.getName(), e.getMessage(), e);
            }
        } else {
            logger.info("Scenario passed: {}", scenario.getName());
        }
    }

    /**
     * After hook to save full page screenshot to file on failure
     * Runs with order 1 (runs after order 2, before order 0)
     * @param scenario Current Cucumber scenario
     * @throws IOException if screenshot saving fails
     */
    @After(order = 1)
    public void saveScreenshot(Scenario scenario) throws IOException {
        if (scenario.isFailed()) {
            logger.info("Saving full page screenshot for failed scenario: {}", scenario.getName());

            try {
                String dateTime = dateTimeFormat();
                String screenshotName = sanitizeFileName(scenario.getName());
                String screenshotPath = "." + File.separator + SCREENSHOTS_DIRECTORY + File.separator
                        + screenshotName + "-" + dateTime + JPG_EXTENSION;

                // Create screenshots directory if it doesn't exist
                createDirectoryIfNotExists(SCREENSHOTS_DIRECTORY);

                Screenshot screenshot = new AShot()
                        .shootingStrategy(ShootingStrategies.viewportPasting(VIEWPORT_PASTING_SCROLL_TIMEOUT))
                        .takeScreenshot(driver);

                ImageIO.write(screenshot.getImage(), IMAGE_FORMAT, new File(screenshotPath));
                logger.info("Full page screenshot saved: {}", screenshotPath);
            } catch (Exception e) {
                logger.error("Failed to save full page screenshot for scenario: {} - Error: {}",
                        scenario.getName(), e.getMessage(), e);
                throw e;
            }
        }
    }

    /**
     * Deletes files older than specified number of days from the given directory
     * @param directory Directory name to clean up
     */
    public void deleteFiles(String directory) {
        logger.info("Cleaning up old files from directory: {}", directory);

        String dirPath = "." + File.separator + directory;
        File directoryFile = new File(dirPath);
        File[] fileList = directoryFile.listFiles();

        if (fileList != null && fileList.length > 0) {
            int deletedCount = 0;
            for (File file : fileList) {
                long diff = new Date().getTime() - file.lastModified();
                long cutoff = NUM_DAYS_TO_KEEP_FILES * MILLISECONDS_IN_DAY;

                if (diff > cutoff) {
                    try {
                        FileUtils.forceDelete(file);
                        deletedCount++;
                        logger.debug("Deleted old file: {}", file.getName());
                    } catch (Exception e) {
                        logger.warn("Failed to delete file: {} - Error: {}", file.getName(), e.getMessage());
                    }
                }
            }
            logger.info("Deleted {} old files from directory: {}", deletedCount, directory);
        } else {
            logger.debug("No files found in directory: {} or directory doesn't exist", directory);
        }
    }

    /**
     * Gets the current scenario name
     * @return Current scenario name
     */
    public String scenarioName() {
        return scenario != null ? scenario.getName() : "Unknown Scenario";
    }

    /**
     * Formats current date as MM-dd-yyyy
     * @return Formatted date string
     */
    public String dateFormat() {
        DateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT_PATTERN);
        Date date = new Date();
        return dateFormat.format(date);
    }

    /**
     * Formats current date and time as MM-dd-yyyy-HH-mm-ss
     * @return Formatted date-time string
     */
    public String dateTimeFormat() {
        DateFormat dateFormat = new SimpleDateFormat(DATE_TIME_FORMAT_PATTERN);
        Date date = new Date();
        return dateFormat.format(date);
    }

    /**
     * Sanitizes file name by replacing spaces with underscores
     * @param fileName Original file name
     * @return Sanitized file name
     */
    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "screenshot";
        }
        return fileName.replaceAll(" ", "_").replaceAll("[^a-zA-Z0-9_-]", "");
    }

    /**
     * Creates directory if it doesn't exist
     * @param directoryName Name of the directory to create
     */
    private void createDirectoryIfNotExists(String directoryName) {
        File directory = new File("." + File.separator + directoryName);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                logger.info("Created directory: {}", directoryName);
            } else {
                logger.warn("Failed to create directory: {}", directoryName);
            }
        }
    }

    /**
     * Gets the current scenario status
     * @return true if scenario passed, false if failed
     */
    public static boolean isScenarioPassed() {
        return scenario != null && !scenario.isFailed();
    }

    /**
     * Gets the current scenario tags
     * @return Scenario tags as string
     */
    public static String getScenarioTags() {
        return scenario != null ? scenario.getSourceTagNames().toString() : "";
    }

    /**
     * Gets the current scenario ID
     * @return Scenario ID
     */
    public static String getScenarioId() {
        return scenario != null ? scenario.getId() : "";
    }

    /**
     * Logs test step information to extent report
     * @param stepDescription Description of the test step
     */
    public static void logStep(String stepDescription) {
        if (test != null) {
            test.info(stepDescription);
            logger.info("Test Step: {}", stepDescription);
        }
    }

    /**
     * Logs pass status to extent report
     * @param message Pass message
     */
    public static void logPass(String message) {
        if (test != null) {
            test.pass(message);
            logger.info("PASS: {}", message);
        }
    }

    /**
     * Logs fail status to extent report
     * @param message Fail message
     */
    public static void logFail(String message) {
        if (test != null) {
            test.fail(message);
            logger.error("FAIL: {}", message);
        }
    }

    /**
     * Logs warning to extent report
     * @param message Warning message
     */
    public static void logWarning(String message) {
        if (test != null) {
            test.warning(message);
            logger.warn("WARNING: {}", message);
        }
    }

    /**
     * Logs skip status to extent report
     * @param message Skip message
     */
    public static void logSkip(String message) {
        if (test != null) {
            test.skip(message);
            logger.info("SKIP: {}", message);
        }
    }

    /**
     * Quits the driver if it's still active
     */
    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
                logger.info("WebDriver quit successfully");
            } catch (Exception e) {
                logger.error("Failed to quit WebDriver: {}", e.getMessage(), e);
            }
        }
    }
}