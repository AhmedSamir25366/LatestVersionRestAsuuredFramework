package hooks;
import base.TestBase;
import org.junit.After;
import org.junit.Before;




public class TestHook extends TestBase {

    // Constructor that accepts runtime parameters (handled by TestBase)
    public TestHook(String apiVersion, String environment, String logLevel) {
        // Initialize the managers by calling TestBase's initializeTestExecution method
        initializeTestExecution(apiVersion, environment, logLevel);
    }

    // Setup method to initialize resources before each test
    @Before
    public void setUp() {
        // Log the initialization process
        logMessage("Test setup initialized.");
    }

    // Simple teardown method for cleanup after tests
    @After
    public void tearDown() {
        // Log the teardown process
        logMessage("Test execution teardown started.");

        // Log the completion of teardown
        logMessage("Test execution teardown completed.");
    }
}
