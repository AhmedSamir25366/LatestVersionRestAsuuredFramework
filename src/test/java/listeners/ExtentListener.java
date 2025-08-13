package listeners;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import logging.ReportLogger;



public class ExtentListener implements ITestListener {
	

    @Override
    public void onTestStart(ITestResult result) {
        ReportLogger.startTest(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ReportLogger.logPass("Test Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ReportLogger.logFail("Test Failed: " + result.getThrowable());

        // Capture screenshot using your ScreenshotRecorder class
        //String screenshotPath = ScreenshotRecorder.captureScreenshot(result.getMethod().getMethodName());

        try {
            // Add screenshot to report
           // ReportLogger.getTest().addScreenCaptureFromPath(screenshotPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ReportLogger.logSkip("Test Skipped: " + result.getMethod().getMethodName());
    }

    @Override
    public void onStart(ITestContext context) {
        // You can initialize report here if needed
    }

    @Override
    public void onFinish(ITestContext context) {
        ReportLogger.endReport();
    }
	

}
