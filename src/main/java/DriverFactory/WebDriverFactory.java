package DriverFactory;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * WebDriverFactory class for managing WebDriver instances
 * Supports Chrome, Firefox, Safari, and Edge browsers
 * Implements thread-safe driver management using ThreadLocal
 */
public class WebDriverFactory {

    private static final Logger logger = LoggerFactory.getLogger(WebDriverFactory.class);

    // Browser type constants
    private static final String BROWSER_CHROME = "chrome";
    private static final String BROWSER_FIREFOX = "firefox";
    private static final String BROWSER_SAFARI = "safari";
    private static final String BROWSER_EDGE = "edge";

    // Timeout constants
    private static final long DEFAULT_WAIT_TIMEOUT_SECONDS = 15;
    private static final long FLUENT_WAIT_POLLING_SECONDS = 5;
    private static final long PAGE_REFRESH_WAIT_MILLIS = 3000;
    private static final long IMPLICIT_WAIT_SECONDS = 10;
    private static final long PAGE_LOAD_TIMEOUT_SECONDS = 30;
    private static final long SCRIPT_TIMEOUT_SECONDS = 30;

    // Chrome preferences constants
    private static final String PREF_POPUPS = "profile.default_content_settings.popups";
    private static final String PREF_CREDENTIALS_SERVICE = "credentials_enable_service";
    private static final String PREF_PASSWORD_MANAGER = "profile.password_manager_enabled";
    private static final String PREF_DOWNLOAD_DIRECTORY = "download.default_directory";

    // Chrome arguments constants
    private static final String ARG_START_MAXIMIZED = "--start-maximized";
    private static final String ARG_INCOGNITO = "--incognito";
    private static final String ARG_REMOTE_ALLOW_ORIGINS = "--remote-allow-origins=*";
    private static final String ARG_DISABLE_NOTIFICATIONS = "--disable-notifications";
    private static final String ARG_DISABLE_POPUP_BLOCKING = "--disable-popup-blocking";
    private static final String ARG_DISABLE_INFOBARS = "--disable-infobars";
    private static final String ARG_DISABLE_GPU = "--disable-gpu";
    private static final String ARG_NO_SANDBOX = "--no-sandbox";
    private static final String ARG_DISABLE_DEV_SHM = "--disable-dev-shm-usage";

    // Headless mode argument
    private static final String ARG_HEADLESS = "--headless=new";

    public static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
    public static String downloadPath = System.getProperty("user.home") + File.separator + "Downloads";
    public static WebDriverWait wait;
    public static Wait<WebDriver> fluentWait;
    public static WebDriver driver;

    /**
     * Initializes WebDriver based on the specified browser type
     * @param browser Browser type (chrome, firefox, safari, edge)
     * @return WebDriver instance
     */
    public WebDriver init_driver(String browser) {
        logger.info("Initializing WebDriver for browser: {}", browser);

        try {
            String browserLower = browser.toLowerCase().trim();

            switch (browserLower) {
                case BROWSER_CHROME:
                    initializeChromeDriver();
                    break;
                case BROWSER_FIREFOX:
                    initializeFirefoxDriver();
                    break;
                case BROWSER_SAFARI:
                    initializeSafariDriver();
                    break;
                case BROWSER_EDGE:
                    initializeEdgeDriver();
                    break;
                default:
                    logger.error("Invalid browser type specified: {}", browser);
                    throw new IllegalArgumentException("Please pass the correct browser value: " + browser);
            }

            configureDriver();
            initializeWaits();

            logger.info("WebDriver initialized successfully for browser: {}", browser);
            return getDriver();

        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver for browser: {} - Error: {}", browser, e.getMessage(), e);
            throw new RuntimeException("Failed to initialize WebDriver: " + e.getMessage(), e);
        }
    }

    /**
     * Initializes WebDriver with headless mode option
     * @param browser Browser type
     * @param headless true for headless mode, false for normal mode
     * @return WebDriver instance
     */
    public WebDriver init_driver(String browser, boolean headless) {
        logger.info("Initializing WebDriver for browser: {} with headless: {}", browser, headless);

        try {
            String browserLower = browser.toLowerCase().trim();

            switch (browserLower) {
                case BROWSER_CHROME:
                    initializeChromeDriver(headless);
                    break;
                case BROWSER_FIREFOX:
                    initializeFirefoxDriver(headless);
                    break;
                case BROWSER_EDGE:
                    initializeEdgeDriver(headless);
                    break;
                case BROWSER_SAFARI:
                    // Safari doesn't support headless mode
                    logger.warn("Safari doesn't support headless mode, launching in normal mode");
                    initializeSafariDriver();
                    break;
                default:
                    logger.error("Invalid browser type specified: {}", browser);
                    throw new IllegalArgumentException("Please pass the correct browser value: " + browser);
            }

            configureDriver();
            initializeWaits();

            logger.info("WebDriver initialized successfully for browser: {} with headless: {}", browser, headless);
            return getDriver();

        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver for browser: {} - Error: {}", browser, e.getMessage(), e);
            throw new RuntimeException("Failed to initialize WebDriver: " + e.getMessage(), e);
        }
    }

    /**
     * Initializes Chrome WebDriver
     */
    private void initializeChromeDriver() {
        logger.info("Setting up Chrome WebDriver");
        WebDriverManager.chromedriver().setup();
        tlDriver.set(new ChromeDriver(chromeOptions()));
        logger.info("Chrome WebDriver initialized successfully");
    }

    /**
     * Initializes Chrome WebDriver with headless option
     * @param headless true for headless mode
     */
    private void initializeChromeDriver(boolean headless) {
        logger.info("Setting up Chrome WebDriver with headless: {}", headless);
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = chromeOptions();
        if (headless) {
            options.addArguments(ARG_HEADLESS);
            options.addArguments(ARG_DISABLE_GPU);
            options.addArguments(ARG_NO_SANDBOX);
            options.addArguments(ARG_DISABLE_DEV_SHM);
        }
        tlDriver.set(new ChromeDriver(options));
        logger.info("Chrome WebDriver initialized successfully with headless: {}", headless);
    }

    /**
     * Initializes Firefox WebDriver
     */
    private void initializeFirefoxDriver() {
        logger.info("Setting up Firefox WebDriver");
        WebDriverManager.firefoxdriver().setup();
        tlDriver.set(new FirefoxDriver(firefoxOptions()));
        logger.info("Firefox WebDriver initialized successfully");
    }

    /**
     * Initializes Firefox WebDriver with headless option
     * @param headless true for headless mode
     */
    private void initializeFirefoxDriver(boolean headless) {
        logger.info("Setting up Firefox WebDriver with headless: {}", headless);
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = firefoxOptions();
        if (headless) {
            options.addArguments("--headless");
        }
        tlDriver.set(new FirefoxDriver(options));
        logger.info("Firefox WebDriver initialized successfully with headless: {}", headless);
    }

    /**
     * Initializes Safari WebDriver
     */
    private void initializeSafariDriver() {
        logger.info("Setting up Safari WebDriver");
        WebDriverManager.safaridriver().setup();
        tlDriver.set(new SafariDriver());
        logger.info("Safari WebDriver initialized successfully");
    }

    /**
     * Initializes Edge WebDriver
     */
    private void initializeEdgeDriver() {
        logger.info("Setting up Edge WebDriver");
        WebDriverManager.edgedriver().setup();
        tlDriver.set(new EdgeDriver(edgeOptions()));
        logger.info("Edge WebDriver initialized successfully");
    }

    /**
     * Initializes Edge WebDriver with headless option
     * @param headless true for headless mode
     */
    private void initializeEdgeDriver(boolean headless) {
        logger.info("Setting up Edge WebDriver with headless: {}", headless);
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = edgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        tlDriver.set(new EdgeDriver(options));
        logger.info("Edge WebDriver initialized successfully with headless: {}", headless);
    }

    /**
     * Configures driver with common settings
     */
    private void configureDriver() {
        logger.info("Configuring WebDriver settings");
        WebDriver currentDriver = getDriver();

        if (currentDriver != null) {
            currentDriver.manage().deleteAllCookies();
            currentDriver.manage().window().maximize();
            currentDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT_SECONDS));
            currentDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT_SECONDS));
            currentDriver.manage().timeouts().scriptTimeout(Duration.ofSeconds(SCRIPT_TIMEOUT_SECONDS));
            driver = currentDriver;
            logger.info("WebDriver configured successfully");
        } else {
            logger.error("WebDriver is null, cannot configure settings");
            throw new RuntimeException("WebDriver initialization failed - driver is null");
        }
    }

    /**
     * Initializes WebDriverWait and FluentWait instances
     */
    private void initializeWaits() {
        logger.info("Initializing wait instances");
        wait = new WebDriverWait(tlDriver.get(), Duration.ofSeconds(DEFAULT_WAIT_TIMEOUT_SECONDS));
        fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(DEFAULT_WAIT_TIMEOUT_SECONDS))
                .pollingEvery(Duration.ofSeconds(FLUENT_WAIT_POLLING_SECONDS))
                .ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
        logger.info("Wait instances initialized successfully");
    }

    /**
     * Gets the current thread's WebDriver instance
     * @return WebDriver instance for current thread
     */
    public static synchronized WebDriver getDriver() {
        return tlDriver.get();
    }

    /**
     * Gets the current thread's WebDriver instance for URL operations
     * @return WebDriver instance for current thread
     */
    public static synchronized WebDriver getURL() {
        return tlDriver.get();
    }

    /**
     * Creates and returns ChromeOptions with default configurations
     * @return Configured ChromeOptions
     */
    public ChromeOptions chromeOptions() {
        logger.debug("Creating Chrome options");

        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setAcceptInsecureCerts(true);
        chromeOptions.addArguments(ARG_START_MAXIMIZED);
        chromeOptions.addArguments(ARG_INCOGNITO);
        chromeOptions.addArguments(ARG_REMOTE_ALLOW_ORIGINS);
        chromeOptions.addArguments(ARG_DISABLE_NOTIFICATIONS);
        chromeOptions.addArguments(ARG_DISABLE_POPUP_BLOCKING);
        chromeOptions.addArguments(ARG_DISABLE_INFOBARS);

        Map<String, Object> prefs = new HashMap<>();
        prefs.put(PREF_POPUPS, 0);
        prefs.put(PREF_CREDENTIALS_SERVICE, false);
        prefs.put(PREF_PASSWORD_MANAGER, false);
        prefs.put(PREF_DOWNLOAD_DIRECTORY, downloadPath);

        chromeOptions.setExperimentalOption("prefs", prefs);
        chromeOptions.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));

        logger.debug("Chrome options created successfully");
        return chromeOptions;
    }

    /**
     * Creates and returns FirefoxOptions with default configurations
     * @return Configured FirefoxOptions
     */
    public FirefoxOptions firefoxOptions() {
        logger.debug("Creating Firefox options");

        FirefoxOptions firefoxOptions = new FirefoxOptions();
        firefoxOptions.setAcceptInsecureCerts(true);
        firefoxOptions.addArguments("--width=1920");
        firefoxOptions.addArguments("--height=1080");

        // Set Firefox preferences
        firefoxOptions.addPreference("browser.download.folderList", 2);
        firefoxOptions.addPreference("browser.download.dir", downloadPath);
        firefoxOptions.addPreference("browser.helperApps.neverAsk.saveToDisk",
                "application/pdf,application/octet-stream,application/x-pdf,application/vnd.pdf");
        firefoxOptions.addPreference("pdfjs.disabled", true);

        logger.debug("Firefox options created successfully");
        return firefoxOptions;
    }

    /**
     * Creates and returns EdgeOptions with default configurations
     * @return Configured EdgeOptions
     */
    public EdgeOptions edgeOptions() {
        logger.debug("Creating Edge options");

        EdgeOptions edgeOptions = new EdgeOptions();
        edgeOptions.setAcceptInsecureCerts(true);
        edgeOptions.addArguments(ARG_START_MAXIMIZED);
        edgeOptions.addArguments(ARG_REMOTE_ALLOW_ORIGINS);
        edgeOptions.addArguments(ARG_DISABLE_NOTIFICATIONS);
        edgeOptions.addArguments("--inprivate");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put(PREF_POPUPS, 0);
        prefs.put(PREF_CREDENTIALS_SERVICE, false);
        prefs.put(PREF_PASSWORD_MANAGER, false);
        prefs.put(PREF_DOWNLOAD_DIRECTORY, downloadPath);

        edgeOptions.setExperimentalOption("prefs", prefs);

        logger.debug("Edge options created successfully");
        return edgeOptions;
    }

    /**
     * Refreshes the current page
     * @throws InterruptedException if thread sleep is interrupted
     */
    public void pageRefresh() throws InterruptedException {
        logger.info("Refreshing the current page");
        try {
            driver.navigate().refresh();
            Thread.sleep(PAGE_REFRESH_WAIT_MILLIS);
            logger.info("Page refreshed successfully");
        } catch (InterruptedException e) {
            logger.error("Page refresh interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    /**
     * Refreshes the current page with custom wait time
     * @param waitTimeMillis Wait time in milliseconds after refresh
     * @throws InterruptedException if thread sleep is interrupted
     */
    public void pageRefresh(long waitTimeMillis) throws InterruptedException {
        logger.info("Refreshing the current page with wait time: {} ms", waitTimeMillis);
        try {
            driver.navigate().refresh();
            Thread.sleep(waitTimeMillis);
            logger.info("Page refreshed successfully");
        } catch (InterruptedException e) {
            logger.error("Page refresh interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    /**
     * Navigates to the specified URL
     * @param url URL to navigate to
     */
    public void navigateURL(String url) {
        logger.info("Navigating to URL: {}", url);
        try {
            if (url == null || url.trim().isEmpty()) {
                throw new IllegalArgumentException("URL cannot be null or empty");
            }
            driver.navigate().to(url);
            logger.info("Successfully navigated to URL: {}", url);
        } catch (Exception e) {
            logger.error("Failed to navigate to URL: {} - Error: {}", url, e.getMessage(), e);
            throw new RuntimeException("Failed to navigate to URL: " + url, e);
        }
    }

    /**
     * Navigates to the specified URL using get method
     * @param url URL to navigate to
     */
    public void getURL(String url) {
        logger.info("Getting URL: {}", url);
        try {
            if (url == null || url.trim().isEmpty()) {
                throw new IllegalArgumentException("URL cannot be null or empty");
            }
            driver.get(url);
            logger.info("Successfully loaded URL: {}", url);
        } catch (Exception e) {
            logger.error("Failed to get URL: {} - Error: {}", url, e.getMessage(), e);
            throw new RuntimeException("Failed to get URL: " + url, e);
        }
    }

    /**
     * Navigates back to the previous page
     */
    public void navigateBack() {
        logger.info("Navigating back to previous page");
        try {
            driver.navigate().back();
            logger.info("Successfully navigated back");
        } catch (Exception e) {
            logger.error("Failed to navigate back: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to navigate back", e);
        }
    }

    /**
     * Navigates forward to the next page
     */
    public void navigateForward() {
        logger.info("Navigating forward to next page");
        try {
            driver.navigate().forward();
            logger.info("Successfully navigated forward");
        } catch (Exception e) {
            logger.error("Failed to navigate forward: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to navigate forward", e);
        }
    }

    /**
     * Gets the current page URL
     * @return Current page URL
     */
    public String getCurrentURL() {
        String url = driver.getCurrentUrl();
        logger.info("Current URL: {}", url);
        return url;
    }

    /**
     * Gets the current page title
     * @return Current page title
     */
    public String getPageTitle() {
        String title = driver.getTitle();
        logger.info("Current page title: {}", title);
        return title;
    }

    /**
     * Gets the page source
     * @return Page source HTML
     */
    public String getPageSource() {
        logger.debug("Getting page source");
        return driver.getPageSource();
    }

    /**
     * Quits the WebDriver and removes from ThreadLocal
     */
    public static void quitDriver() {
        logger.info("Quitting WebDriver");
        try {
            WebDriver currentDriver = tlDriver.get();
            if (currentDriver != null) {
                currentDriver.quit();
                tlDriver.remove();
                driver = null;
                logger.info("WebDriver quit successfully");
            } else {
                logger.warn("WebDriver is already null");
            }
        } catch (Exception e) {
            logger.error("Failed to quit WebDriver: {}", e.getMessage(), e);
        }
    }

    /**
     * Closes the current browser window
     */
    public static void closeCurrentWindow() {
        logger.info("Closing current browser window");
        try {
            WebDriver currentDriver = tlDriver.get();
            if (currentDriver != null) {
                currentDriver.close();
                logger.info("Current window closed successfully");
            } else {
                logger.warn("WebDriver is null, cannot close window");
            }
        } catch (Exception e) {
            logger.error("Failed to close current window: {}", e.getMessage(), e);
        }
    }

    /**
     * Deletes all cookies
     */
    public void deleteAllCookies() {
        logger.info("Deleting all cookies");
        try {
            driver.manage().deleteAllCookies();
            logger.info("All cookies deleted successfully");
        } catch (Exception e) {
            logger.error("Failed to delete cookies: {}", e.getMessage(), e);
        }
    }

    /**
     * Maximizes the browser window
     */
    public void maximizeWindow() {
        logger.info("Maximizing browser window");
        try {
            driver.manage().window().maximize();
            logger.info("Browser window maximized successfully");
        } catch (Exception e) {
            logger.error("Failed to maximize window: {}", e.getMessage(), e);
        }
    }

    /**
     * Sets the browser window size
     * @param width Window width
     * @param height Window height
     */
    public void setWindowSize(int width, int height) {
        logger.info("Setting window size to: {}x{}", width, height);
        try {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(width, height));
            logger.info("Window size set successfully to: {}x{}", width, height);
        } catch (Exception e) {
            logger.error("Failed to set window size: {}", e.getMessage(), e);
        }
    }

    /**
     * Checks if the driver is active and not null
     * @return true if driver is active, false otherwise
     */
    public static boolean isDriverActive() {
        try {
            WebDriver currentDriver = tlDriver.get();
            if (currentDriver != null) {
                currentDriver.getTitle(); // This will throw exception if driver is dead
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.debug("Driver is not active: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets the download path
     * @return Download path
     */
    public static String getDownloadPath() {
        return downloadPath;
    }

    /**
     * Sets the download path
     * @param path New download path
     */
    public static void setDownloadPath(String path) {
        logger.info("Setting download path to: {}", path);
        downloadPath = path;
    }

    /**
     * Gets the WebDriverWait instance
     * @return WebDriverWait instance
     */
    public static WebDriverWait getWait() {
        return wait;
    }

    /**
     * Gets the FluentWait instance
     * @return FluentWait instance
     */
    public static Wait<WebDriver> getFluentWait() {
        return fluentWait;
    }

    /**
     * Creates a new WebDriverWait with custom timeout
     * @param timeoutSeconds Timeout in seconds
     * @return WebDriverWait instance
     */
    public static WebDriverWait createWait(long timeoutSeconds) {
        logger.debug("Creating WebDriverWait with timeout: {} seconds", timeoutSeconds);
        return new WebDriverWait(tlDriver.get(), Duration.ofSeconds(timeoutSeconds));
    }

    /**
     * Creates a new FluentWait with custom timeout and polling
     * @param timeoutSeconds Timeout in seconds
     * @param pollingSeconds Polling interval in seconds
     * @return FluentWait instance
     */
    public static Wait<WebDriver> createFluentWait(long timeoutSeconds, long pollingSeconds) {
        logger.debug("Creating FluentWait with timeout: {} seconds, polling: {} seconds", timeoutSeconds, pollingSeconds);
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofSeconds(pollingSeconds))
                .ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
    }
}