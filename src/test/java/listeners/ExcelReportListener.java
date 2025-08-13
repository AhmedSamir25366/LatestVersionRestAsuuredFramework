package listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;
import reportbuilder.ExcelReportManager;

public class ExcelReportListener implements ITestListener {

    private ExcelReportManager excelReportManager;

    public ExcelReportListener() {
        excelReportManager = new ExcelReportManager();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        excelReportManager.generateExcelReport(result.getName(), "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        excelReportManager.generateExcelReport(result.getName(), "FAIL");
    }

    // Implement other ITestListener methods as needed
}
