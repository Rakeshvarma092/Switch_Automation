package pageComponents;

import org.apache.logging.log4j.core.Core;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utilities.ConfigReader;
import utilities.DriverUtils;
import utilities.OdsReader;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class HomePage extends DriverUtils {
    private WebDriver driver;

    // ==================== LOCATORS ====================
    @FindBy(xpath = "//h6[normalize-space()='SWITCH OVERVIEW']")
    private WebElement verify_HeaderName;

    // ==================== CONSTRUCTOR ====================
    public HomePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== ACTION METHODS ====================
    public boolean isHeaderNameDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(verify_HeaderName));
            return verify_HeaderName.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

}