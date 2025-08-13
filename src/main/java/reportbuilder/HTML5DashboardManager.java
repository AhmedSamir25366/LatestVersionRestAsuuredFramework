package reportbuilder;

import java.io.FileWriter;
import java.io.IOException;

public class HTML5DashboardManager {

    // Method to generate the HTML5 dashboard report
    public void generateDashboardReport(int totalTests, int passedTests, int failedTests, String[] testNames, String[] statuses) {
        try (FileWriter writer = new FileWriter("test_dashboard.html")) {
            // HTML Structure
            writer.write("<html><head><title>Test Execution Dashboard</title>");
            writer.write("<script src='https://cdn.jsdelivr.net/npm/chart.js'></script>");
            writer.write("<style> body { font-family: Arial, sans-serif; } </style>");
            writer.write("</head><body>");
            writer.write("<h1>Test Execution Dashboard</h1>");
            writer.write("<div><strong>Total Tests: </strong>" + totalTests + "</div>");
            writer.write("<div><strong>Passed: </strong>" + passedTests + "</div>");
            writer.write("<div><strong>Failed: </strong>" + failedTests + "</div>");

            // Create a chart for test status distribution (Passed vs Failed)
            writer.write("<canvas id='statusChart' width='400' height='200'></canvas>");

            // Adding JavaScript for Chart.js
            writer.write("<script>");
            writer.write("var ctx = document.getElementById('statusChart').getContext('2d');");
            writer.write("var statusChart = new Chart(ctx, {");
            writer.write("    type: 'pie',");
            writer.write("    data: {");
            writer.write("        labels: ['Passed', 'Failed'],");
            writer.write("        datasets: [{");
            writer.write("            label: 'Test Status',");
            writer.write("            data: [" + passedTests + "," + failedTests + "],");
            writer.write("            backgroundColor: ['#4CAF50', '#F44336']");
            writer.write("        }]");
            writer.write("    }");
            writer.write("});");
            writer.write("</script>");
            writer.write("</body></html>");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
