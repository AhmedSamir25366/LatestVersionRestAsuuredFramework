package base;
import http.HttpRequestExecutor;
import managers.*;
import network.UrlBuilder;
import security.SecurityManager;




public class TestBase {

    private ApiVersionManager apiVersionManager;
    private EnvironmentManager environmentManager;
    private LogManager logManager;
    private HttpRequestExecutor httpRequestExecutor;
    private UrlBuilder urlBuilder;

    // SecurityManager instance
    private SecurityManager securityManager;

    // Method to initialize the test execution
    public void initializeTestExecution(String apiVersion, String environment, String logLevel) {
        try {
            // Initialize the manager classes
            this.apiVersionManager = new ApiVersionManager(apiVersion);
            this.environmentManager = new EnvironmentManager(environment);
            this.logManager = new LogManager(logLevel);

            // Initialize UrlBuilder and HttpRequestExecutor
            this.urlBuilder = new UrlBuilder(environmentManager, apiVersionManager);
            this.httpRequestExecutor = new HttpRequestExecutor(urlBuilder);

            // Initialize SecurityManager (Singleton instance is automatically created)
            this.securityManager = SecurityManager.getInstance();

            // Log initialization message
            logMessage("Test execution initialized for environment: " + environment + ", API version: " + apiVersion);

        } catch (Exception e) {
            logMessage("Error initializing test execution: " + e.getMessage());
            throw e;  // Rethrow to fail the test if initialization fails
        }
    }

    // Method to set the JWT token after login
    public void setJwtToken(String token) {
        if (securityManager != null) {
            securityManager.setJwtToken(token);  // Store the JWT token in SecurityManager
        }
    }

    // Getter for the JWT token from SecurityManager
    public String getJwtToken() {
        if (securityManager == null) {
            throw new IllegalStateException("SecurityManager is not initialized.");
        }
        return securityManager.getJwtToken();  // Get JWT token from SecurityManager
    }

    // Getter for userRole from SecurityManager
    public String getUserRole() {
        if (securityManager == null) {
            throw new IllegalStateException("SecurityManager is not initialized.");
        }
        return securityManager.getUserRole();  // Get user role from SecurityManager
    }

    // Getter for userId from SecurityManager
    public String getUserId() {
        if (securityManager == null) {
            throw new IllegalStateException("SecurityManager is not initialized.");
        }
        return securityManager.getUserId();  // Get user ID from SecurityManager
    }

    // Getter for HttpRequestExecutor instance
    public HttpRequestExecutor getHttpRequestExecutor() {
        return httpRequestExecutor;
    }

    public ApiVersionManager getApiVersionManager() {
        return apiVersionManager;
    }

    public EnvironmentManager getEnvironmentManager() {
        return environmentManager;
    }

    public LogManager getLogManager() {
        return logManager;
    }

    public UrlBuilder getUrlBuilder() {
        return urlBuilder;
    }

    // Method to log messages
    public void logMessage(String message) {
        logManager.log(message);
    }

    // Method to clear stored information (JWT, userRole, userId)
    public void clearSecurityData() {
        if (securityManager != null) {
            securityManager.clear();  // Clear all stored information from SecurityManager
        }
    }
}
