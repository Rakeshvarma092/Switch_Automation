package testRunner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = {"@testData/rerun.txt"},
        glue = {"stepDefinitions"},
        plugin = {
                "pretty",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "rerun:testData/rerun-second-attempt.txt"
        },
        monochrome = true
)
public class FailedRunnerUI {

    private static final Logger logger = LoggerFactory.getLogger(FailedRunnerUI.class);
}