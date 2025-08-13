package listeners;

import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.Reporter;
import org.testng.xml.XmlSuite;
import reportbuilder.JUnitReportManager;

import java.util.List;

public class JUnitReportListener implements IReporter {

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        try {
            // Get the path to the JUnit XML report file
            String junitReportPath = outputDirectory + "/testng-results.xml"; // Or wherever your JUnit XML is generated

            // Path where you want to save the custom HTML report
            String htmlReportPath = outputDirectory + "/JUnitReport.html";

            // Call the JUnitReportManager to generate the custom report
            JUnitReportManager reportManager = new JUnitReportManager();
            reportManager.generateJUnitReport(junitReportPath, htmlReportPath);

            // Optionally, log the report generation success
            Reporter.log("JUnit Report generated at: " + htmlReportPath, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
