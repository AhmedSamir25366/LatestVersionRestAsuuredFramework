package listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.Listeners;
import reportbuilder.CustomHTMLReportManager;


@Listeners(CustomHTMLListener.class)
public class CustomHTMLListener implements ITestListener {
    private CustomHTMLReportManager customHTMLReportManager;

    public CustomHTMLListener() {
        customHTMLReportManager = new CustomHTMLReportManager();
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Test starts, you can initialize anything if needed
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        // Test passed, generate report for this test case
        customHTMLReportManager.generateReport(result.getName(), "Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        // Test failed, generate report for this test case
        customHTMLReportManager.generateReport(result.getName(), "Failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // Test skipped, handle accordingly
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Test failed but within success percentage, if applicable
    }

    @Override
    public void onStart(ITestContext context) {
        // Test suite starts
    }

    @Override
    public void onFinish(ITestContext context) {
        // Test suite finishes
    }
}

