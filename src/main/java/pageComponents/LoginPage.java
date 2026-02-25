package pageComponents;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.ConfigReader;

import java.time.Duration;

public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ==================== LOCATORS ====================
    @FindBy(xpath = "//h6[normalize-space()='Login']")
    private WebElement verify_TitleName;
    @FindBy(xpath = "//input[@name='userName']")
    private WebElement txt_EmailID;
    @FindBy(xpath = "//input[@name='password']")
    private WebElement txt_Password;
    @FindBy(xpath = "//button[normalize-space()='Login']")
    private WebElement btn_Login;
    @FindBy(xpath = "//h6[normalize-space()='SWITCH OVERVIEW']")
    private WebElement verify_HeaderName;

    // ==================== CONSTRUCTOR ====================

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(2));
        PageFactory.initElements(driver, this);
    }
    // ==================== ACTION METHODS ====================

    public boolean isLoginTitleDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(verify_TitleName));
            return verify_TitleName.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    public void enterEmailID(String email) {
        wait.until(ExpectedConditions.visibilityOf(txt_EmailID));
        txt_EmailID.clear();
        txt_EmailID.sendKeys(email);
    }
    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(txt_Password));
        txt_Password.clear();
        txt_Password.sendKeys(password);
    }
    public void clickLoginButton() {
        wait.until(ExpectedConditions.elementToBeClickable(btn_Login));
        btn_Login.click();
    }


}