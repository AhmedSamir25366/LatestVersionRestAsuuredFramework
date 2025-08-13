package reportbuilder;

import java.io.FileWriter;
import java.io.IOException;

public class MarkdownReportManager {

    // Method to generate the Markdown report
    public void generateMarkdownReport(int totalTests, int passedTests, int failedTests, String[] testNames, String[] statuses) {
        try (FileWriter writer = new FileWriter("test_report.md")) {
            writer.write("# Test Report\n\n");
            writer.write("## Summary\n");
            writer.write("- **Total Tests**: " + totalTests + "\n");
            writer.write("- **Passed**: " + passedTests + "\n");
            writer.write("- **Failed**: " + failedTests + "\n");

            writer.write("\n## Detailed Results\n");
            writer.write("| Test Case | Status  |\n");
            writer.write("|-----------|---------|\n");

            // Loop through the test data and write them in Markdown format
            for (int i = 0; i < testNames.length; i++) {
                writer.write("| " + testNames[i] + " | " + statuses[i] + " |\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
