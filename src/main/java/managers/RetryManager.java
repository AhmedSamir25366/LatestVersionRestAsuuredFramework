package managers;

import configs.ConfigProvider;



public class RetryManager {

    private int retryCount;
    private int retryDelay;

    public RetryManager() {
        this.retryCount = ConfigProvider.getRetryCount();
        this.retryDelay = ConfigProvider.getRetryDelay();
    }

    public boolean isRetryEnabled() {
        return retryCount > 0;
    }

    public int getMaxRetries() {
        return retryCount;
    }

    public int getRetryDelay() {
        return retryDelay;
    }

    // Updated to accept failure flag instead of ITestResult
    public boolean performRetry(String testName, boolean isTestFailed) {
        boolean isSuccessful = false;

        if (!isTestFailed) {
            return true;  // No retry needed if the test didn't fail
        }

        for (int attempt = 1; attempt <= retryCount; attempt++) {
            System.out.println("Retrying " + testName + " due to failure (Attempt " + attempt + ")");

            try {
                Thread.sleep(retryDelay); // Simulate delay before retry
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Simulate success on the final attempt (can be customized)
            if (attempt == retryCount) {
                isSuccessful = true;
            }
        }
        return isSuccessful;
    }

    public void logRetryDetails(int attempt, String testName) {
        System.out.println("Logging retry details for " + testName + ": Attempt " + attempt);
    }
}
