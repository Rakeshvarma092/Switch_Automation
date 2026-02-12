package pageComponents;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.DriverUtils;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;

public class SwitchDestinationPage extends DriverUtils {

    // ==================== LOCATORS ====================
    private static final String SELECT_DROPDOWN = "//span[contains(text(),'%s')]";
    @FindBy(xpath = "//body//app-root//button[4]")
    private WebElement nav_SwitchConfiguration;
    @FindBy(xpath = "//li[contains(text(),' Switch Destination ')]")
    private WebElement select_Configuration;
    @FindBy(xpath = "//p[text()='Switch Configuration']")
    private WebElement verify_HeaderName;
    @FindBy(xpath = "//span[normalize-space()='Create']")
    private WebElement btn_Create;
    @FindBy(xpath = "//p[text()=' New Switch Configuration']")
    private WebElement verify_TitleName;
    @FindBy(xpath = "//mat-select[@name='swdest']")
    private WebElement select_Scheme;
    @FindBy(xpath = "//input[@name='name']")
    private WebElement txt_Name;
    @FindBy(xpath = "//input[@name='acqID']")
    private WebElement txt_AcquirerInstitutionID;
    @FindBy(xpath = "//input[@name='forwardID']")
    private WebElement txt_ForwardID;
    @FindBy(xpath = "//input[@name='pymtfacilitater']")
    private WebElement txt_PaymentFacilitatorID;
    @FindBy(xpath = "//input[@name='grpSignOn']")
    private WebElement txt_GroupSignOn;
    @FindBy(xpath = "//span[normalize-space()='Next']")
    private WebElement btn_Next;
    @FindBy(xpath = "//button[@class='mdc-button mdc-button--outlined mat-mdc-outlined-button mat-accent mat-mdc-button-base']")
    private WebElement btn_Add;
    @FindBy(xpath = "(//mat-select[@id='mat-select-18'])[1]")
    private WebElement select_TransactionType;
    @FindBy(xpath = "(//mat-select[@id='mat-select-20'])[1]")
    private WebElement select_TransactionChannel;
    @FindBy(xpath = "//input[@name='processingCode_0']")
    private WebElement txt_ProcessingCode;
    @FindBy(xpath = "//input[@name='mti_0']")
    private WebElement txt_MTI;
    @FindBy(xpath = "//input[@name='txnExpiry_0']")
    private WebElement txt_TransactionExpiry;
    @FindBy(xpath = "//span[normalize-space()='Next']")
    private WebElement nextButton;

    // ==================== CONSTRUCTOR ====================
    public SwitchDestinationPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== ACTION METHODS ====================
    public void clickSwitchConfigurationNav() {
        wait.until(ExpectedConditions.elementToBeClickable(nav_SwitchConfiguration));
        nav_SwitchConfiguration.click();
    }
    public void selectSwitchDestination() {
        wait.until(ExpectedConditions.elementToBeClickable(select_Configuration));
        select_Configuration.click();
    }
    public boolean isHeaderNameDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(verify_HeaderName));
            return verify_HeaderName.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    public void clickCreateButton() {
        wait.until(ExpectedConditions.elementToBeClickable(btn_Create));
        btn_Create.click();
    }
    public boolean isTitleNameDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(verify_TitleName));
            return verify_TitleName.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    public void setDestinationDetails(String fieldName, String value) {
        switch (fieldName.toUpperCase().trim()) {
            case "SCHEME":
                customDropDownSelection(select_Scheme, By.xpath(String.format(SELECT_DROPDOWN, value)));
                break;
            case "NAME":
                sendKeys(txt_Name, value, true);
                break;
            case "ACQUIRER INSTITUTION ID":
                sendKeys(txt_AcquirerInstitutionID, value, true);
                break;
            case "FORWARD ID":
                sendKeys(txt_ForwardID, value, true);
                break;
            case "PAYMENT FACILITATOR ID":
                sendKeys(txt_PaymentFacilitatorID, value, true);
                break;
            case "GROUP SIGN ON":
                sendKeys(txt_GroupSignOn, value, true);
                break;
            default:
                throw new IllegalArgumentException("Invalid field name supplied for Destination Details: " + fieldName);
        }
    }
    public void clickNextButton() {
        wait.until(ExpectedConditions.elementToBeClickable(btn_Next));
        btn_Next.click();
    }
    public void clickAddButton() {
        wait.until(ExpectedConditions.elementToBeClickable(btn_Add));
        btn_Add.click();
    }

//    public void setTransactionSupportedDetails(String fieldName, String value) {
//        switch (fieldName.toUpperCase()) {
//            case "TRANSACTION TYPE":
//                customDropDownSelection(select_TransactionType, By.xpath(String.format(SELECT_DROPDOWN, value)));
//                break;
//            case "TRANSACTION CHANNEL":
//                customDropDownSelection(select_TransactionChannel, By.xpath(String.format(SELECT_DROPDOWN, value)));
//                break;
//            case "PROCESSING CODE":
//                sendKeys(txt_ProcessingCode, value, true);
//                break;
//            case "MTI":
//                sendKeys(txt_MTI, value, true);
//                break;
//            case "TRANSACTION EXPIRY":
//                sendKeys(txt_TransactionExpiry, value, true);
//                break;
//            default:
//                throw new IllegalArgumentException("Invalid data is supplied in the fieldName ::" + fieldName);
//        }
//    }
//    public void clickNextButtonInTxnSupported() {
//        wait.until(ExpectedConditions.elementToBeClickable(nextButton));
//        nextButton.click();
//    }
//
//    public boolean isSwitchConfigurationPageDisplayed() {
//        try {
//            waitUntilVisible(verify_HeaderName);
//            logger.info("Switch Configuration page is displayed");
//            return true;
//        } catch (Exception e) {
//            logger.warn("Switch Configuration page is not displayed");
//            return false;
//        }
//    }
//    public boolean isNewSwitchConfigurationPageDisplayed() {
//        try {
//            waitUntilVisible(verify_TitleName);
//            logger.info("New Switch Configuration page is displayed");
//            return true;
//        } catch (Exception e) {
//            logger.warn("New Switch Configuration page is not displayed");
//            return false;
//        }
//    }
//    public SwitchDestinationPage navigateToSwitchDestination() {
//        logger.info("Navigating to Switch Destination configuration page");
//        navigateSwitchConfiguration();
//        selectRequiredConfiguration();
//        logger.info("Successfully navigated to Switch Destination configuration page");
//        return this;
//    }
//    public SwitchDestinationPage createNewSwitchConfiguration() {
//        logger.info("Creating new switch configuration");
//        clickCreate();
//        verifyNewSwitchConfigurationPage();
//        logger.info("New switch configuration page opened successfully");
//        return this;
//    }
//
//    public SwitchDestinationPage fillDestinationDetails(String scheme, String name, String acquirerInstitutionId,
//                                                        String forwardingId, String paymentFacilitatorId, String groupSignOn) {
//        logger.info("Filling complete destination details");
//        setDestinationDetails(FIELD_SCHEME, scheme);
//        setDestinationDetails(FIELD_NAME, name);
//        setDestinationDetails(FIELD_ACQUIRER_INSTITUTION_ID, acquirerInstitutionId);
//        setDestinationDetails(FIELD_FORWARDING_ID, forwardingId);
//        setDestinationDetails(FIELD_PAYMENT_FACILITATOR_ID, paymentFacilitatorId);
//        setDestinationDetails(FIELD_GROUP_SIGN_ON, groupSignOn);
//        logger.info("Complete destination details filled successfully");
//        return this;
//    }
//
//    public SwitchDestinationPage fillTransactionSupportedDetails(String transactionType, String transactionChannel,
//                                                                 String processingCode, String mti, String transactionExpiry) {
//        logger.info("Filling complete transaction supported details");
//        setTransactionSupportedDetails(FIELD_TRANSACTION_TYPE, transactionType);
//        setTransactionSupportedDetails(FIELD_TRANSACTION_CHANNEL, transactionChannel);
//        setTransactionSupportedDetails(FIELD_PROCESSING_CODE, processingCode);
//        setTransactionSupportedDetails(FIELD_MTI, mti);
//        setTransactionSupportedDetails(FIELD_TRANSACTION_EXPIRY, transactionExpiry);
//        logger.info("Complete transaction supported details filled successfully");
//        return this;
//    }
}