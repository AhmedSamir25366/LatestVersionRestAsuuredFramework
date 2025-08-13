package listeners;

import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.Reporter;
import org.testng.xml.XmlSuite;
import reportbuilder.HTML5DashboardManager;

import java.util.List;

public class HTML5DashboardListener implements IReporter {

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        try {
            // Sample test data (replace with actual dynamic data)
            int totalTests = 10;
            int passedTests = 8;
            int failedTests = 2;

            String[] testNames = {"Test 1", "Test 2", "Test 3", "Test 4", "Test 5", "Test 6", "Test 7", "Test 8", "Test 9", "Test 10"};
            String[] statuses = {"Passed", "Failed", "Passed", "Passed", "Failed", "Passed", "Passed", "Passed", "Failed", "Passed"};

            // Call the HTML5DashboardManager to generate the interactive HTML report
            HTML5DashboardManager dashboardManager = new HTML5DashboardManager();
            dashboardManager.generateDashboardReport(totalTests, passedTests, failedTests, testNames, statuses);

            // Optionally, log the report generation success
            Reporter.log("HTML5 Dashboard generated at: " + outputDirectory + "/test_dashboard.html", true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
