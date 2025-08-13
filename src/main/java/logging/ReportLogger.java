package logging;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import reportbuilder.ExtentReportManager;

public class ReportLogger {
	
    private static ExtentReports extent = ExtentReportManager.getReportInstance();
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public static void startTest(String testName) {
        ExtentTest extentTest = extent.createTest(testName);
        test.set(extentTest);
    }

    public static void logPass(String message) {
        test.get().pass(message);
    }

    public static void logFail(String message) {
        test.get().fail(message);
    }

    public static void logInfo(String message) {
        test.get().info(message);
    }

    public static void endReport() {
        extent.flush();
    }

    public static ExtentTest getTest() {
        return test.get();
    }
    
    public static void logSkip(String message) {
        getTest().skip(message);
    }

}
