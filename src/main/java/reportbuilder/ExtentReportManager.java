package reportbuilder;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportManager {
	
    private static ExtentReports extent;

    public static ExtentReports getReportInstance() {
        if (extent == null) {
            String path = System.getProperty("user.dir") + "/logging/TestReport.html";
            ExtentSparkReporter reporter = new ExtentSparkReporter(path);
            reporter.config().setReportName("Automation Report");
            reporter.config().setDocumentTitle("NopCommerce Test Results");

            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Tester", "Your Name");
        }
        return extent;
    }

}
