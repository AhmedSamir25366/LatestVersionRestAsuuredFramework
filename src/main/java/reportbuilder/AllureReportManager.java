package reportbuilder;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;

import java.io.File;
import java.io.FileInputStream;





public class AllureReportManager {

    // Set up Allure report configuration and system info
    public static void initializeAllureReport(String browser, String environment) {
        // You can add system properties or other info here to be included in the Allure report
        Allure.addAttachment("Browser Info", "Browser: " + browser);
        Allure.addAttachment("Environment Info", "Environment: " + environment);

        // Add any other system info or configurations as needed
        System.setProperty("allure.results.directory", System.getProperty("user.dir") + "/allure-results");
    }

    // Start a test in Allure report
    public static void startTest(String testName) {
        // Allure doesn't have an explicit startTest method, but we can create a step
        Allure.step("Starting Test: " + testName, Status.PASSED);
    }

    // Log a success message in the Allure report
    public static void logPass(String message) {
        Allure.step(message, Status.PASSED);
    }

    // Log a failure message in the Allure report
    public static void logFail(String message) {
        Allure.step(message, Status.FAILED);
    }

    // Log information in the Allure report
    public static void logInfo(String message) {
        Allure.step(message, Status.PASSED); // Allure logs steps, so we use the step method here
    }

    // Attach a screenshot to the Allure report
    public static void attachScreenshot(String screenshotPath) {
        try {
            Allure.addAttachment("Screenshot", new FileInputStream(new File(screenshotPath)));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error attaching screenshot to Allure report.");
        }
    }

    // End the report
    public static void endReport() {
        // Allure automatically generates the report once tests are completed and results are stored in the allure-results directory
        // Here you can trigger the generation of the report if needed.
        // Allure reports are usually generated when you run allure:serve or allure:generate in your build pipeline.
    }
}
