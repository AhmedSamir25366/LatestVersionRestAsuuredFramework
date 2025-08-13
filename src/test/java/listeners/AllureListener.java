package listeners;
import io.qameta.allure.Allure;
import managers.LogManager;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;



public class AllureListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        Allure.step("Test Started: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Allure.step("Test Passed: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Allure.step("Test Failed: " + result.getMethod().getMethodName());
        Allure.addAttachment("Error Details", result.getThrowable().toString());

        // Attach test logs to Allure (assuming you have a method to capture logs)
        String logs = LogManager.getTestLogs(result.getMethod().getMethodName());
        Allure.addAttachment("Test Logs", logs);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Allure.step("Test Skipped: " + result.getMethod().getMethodName());
    }

    @Override
    public void onStart(ITestContext context) {
        Allure.step("Test Execution Started");
    }

    @Override
    public void onFinish(ITestContext context) {
        Allure.step("Test Execution Finished");
    }
}
