package listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;
import reportbuilder.PDFReportManager;

public class PDFReportListener implements ITestListener {

    private PDFReportManager pdfReportManager;

    public PDFReportListener() {
        pdfReportManager = new PDFReportManager();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        pdfReportManager.generatePDFReport(result.getName(), "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        pdfReportManager.generatePDFReport(result.getName(), "FAIL");
    }

}
