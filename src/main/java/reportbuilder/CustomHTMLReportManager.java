package reportbuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class CustomHTMLReportManager {

    // Method to generate HTML report
    public void generateReport(String testName, String status) {
        // Generate HTML content
        String htmlContent = "<html><head><title>Test Report</title></head><body>";
        htmlContent += "<h1>Test Name: " + testName + "</h1>";
        htmlContent += "<p>Status: " + status + "</p>";
        htmlContent += "</body></html>";

        try {
            // Write the HTML content to a file
            Files.write(Paths.get("report.html"), htmlContent.getBytes(), StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}