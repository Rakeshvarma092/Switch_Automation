package stepDefinitions;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.testng.Assert;
import pageComponents.CorePage;
import pageComponents.LoginPage;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static stepDefinitions.ApplicationHooks.test;

public class CommonUIStepDefinitions extends CorePage {
    public HashMap<String, String> testData = new HashMap();
    public HashMap<Object, Object> loginData = new HashMap();

    public HashMap<Object, Object> organizationData = new HashMap();
    public static HashMap<String, String> customerData = new HashMap<>();
    public static HashMap<String, String> officeData = new HashMap<>();
    public static HashMap<String, String> presentAddressData = new HashMap<>();
    public static HashMap<String, String> cardData = new HashMap<>();
    public static HashMap<String, String> applicationData = new HashMap<>();

    //    private ExtentTest ;
    public CommonUIStepDefinitions() throws IOException, InvalidFormatException {
    }
    //*********************************************** LOGIN PAGE *****************************************************//

    @Given("user navigates to the application URL")
    public void userNavigatesToTheApplicationURL() {
        navigateURL(configReader.getUrlDetails());
    }

    @When("user enters Email ID as {string}")
    public void userEntersEmailIDAs(String email) {
        loginPage.enterEmailID(email);
    }

    @And("user enters Password as {string}")
    public void userEntersPasswordAs(String password) {
        loginPage.enterPassword(password);
    }

    @And("user clicks on Login button")
    public void userClicksOnLoginButton() {
        loginPage.clickLoginButton();
    }

    @When("user performs login with email {string} and password {string}")
    public void userPerformsLoginWithEmailAndPassword(String email, String password) {
        loginPage.enterEmailID(email);
        loginPage.enterPassword(password);
    }

    @Then("Get data from test data sheet {string}")
    public void getDataFromTestDataSheet(String sheetName) {
        try {
            loginData = odsReader.getSheetData(sheetName);
            test.pass("Test Data Retrieved successfully from sheet: " + sheetName);
        } catch (Exception e) {
            test.fail("Failed to load test data from test data sheet: " + sheetName + e.getClass().getSimpleName());
            Assert.fail("Failed to load test data from test data sheet: " + sheetName + e.getClass().getSimpleName());
        }
    }

    // ******************************************** VERIFY PAGES *****************************************************//
    @Then("Verify {string} page is visible")
    public void verifyPageIsVisible(String pageName) {
        try {
            switch (pageName.toUpperCase()) {
                case "LOGIN":
                    loginPage.isLoginTitleDisplayed();
                    break;
                case "SWITCH OVERVIEW":
                    homePage.isHeaderNameDisplayed();
                    break;
                case "SWITCH CONFIGURATION":
                    switchDestinationPage.isHeaderNameDisplayed();
                    break;
                case "NEW SWITCH CONFIGURATION":
                    switchDestinationPage.isTitleNameDisplayed();
                    break;
                default:
                    throw new IllegalArgumentException("Invalid Page Name Supplied: " + pageName);
            }
            test.pass(pageName + "-Page Name Verified successfully");
        } catch (Exception e) {
            test.fail("Failed to load page: " + pageName + " -" + e.getClass().getSimpleName());
            Assert.fail("Failed to load page: " + pageName + " -" + e.getClass().getSimpleName());
        }
    }

//************************************************** HOME PAGE *******************************************************//

    @Then("user should be navigated to the dashboard")
    public void userShouldBeNavigatedToTheDashboard() {
        homePage.isHeaderNameDisplayed();
    }

    @And("user should see the header name as {string}")
    public void userShouldSeeTheHeaderNameAs(String headerName) {
        homePage.isHeaderNameDisplayed();
    }

    @Then("user should see the header name displayed on the dashboard")
    public void userShouldSeeTheHeaderNameDisplayedOnTheDashboards() {
        homePage.isHeaderNameDisplayed();
    }

//********************************************* SWITCH DESTINATION ***************************************************//

    @When("User click on the switch configuration in side panel")
    public void userClickOnTheSwitchConfigurationInSidePanel() {
        switchDestinationPage.clickSwitchConfigurationNav();
    }

    @And("User click on Switch Destination for the switch configuration")
    public void userClickOnSwitchDestinationForTheSwitchConfiguration() {
        switchDestinationPage.selectSwitchDestination();
    }

    @When("user clicks on Create button")
    public void userClicksOnCreateButton() {
        switchDestinationPage.clickCreateButton();
    }

    @And("user set destination details with valid data")
    public void userSetDestinationDetailsWithValidData(String fieldName, String value) {
        switchDestinationPage.setDestinationDetails(fieldName, value);
    }

    @When("User click next button in destination tab")
    public void userClickNextButtonInDestinationTab() {
        switchDestinationPage.clickNextButton();
    }

}