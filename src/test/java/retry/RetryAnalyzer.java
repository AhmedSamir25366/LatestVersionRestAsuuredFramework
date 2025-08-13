package retry;
import managers.RetryManager;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;



public class RetryAnalyzer implements IRetryAnalyzer {

    private RetryManager retryManager;

    public RetryAnalyzer() {
        this.retryManager = new RetryManager();  // Initialize RetryManager with dynamic config
    }

    @Override
    public boolean retry(ITestResult result) {
        boolean shouldRetry = false;

        // Initialize attemptCount when the test fails and retries are enabled
        int attemptCount = 1;  // Start from 1, since we're retrying after failure

        // Check if retries are enabled and the test failed
        if (retryManager.isRetryEnabled() && !result.isSuccess()) {
            // Trigger the retry logic with test name and failure status
            boolean isSuccess = retryManager.performRetry(result.getName(), !result.isSuccess());

            // Log retry details
            retryManager.logRetryDetails(attemptCount, result.getName());

            // Retry if max retries are not reached
            shouldRetry = isSuccess && attemptCount < retryManager.getMaxRetries();
        }

        return shouldRetry;
    }
}
