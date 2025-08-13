package reportbuilder;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileWriter;

public class JUnitReportManager {

    // Method to parse the JUnit XML report and generate a custom HTML report
    public void generateJUnitReport(String reportPath, String outputPath) {
        try {
            // Parse the JUnit XML report
            File file = new File(reportPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("testcase");

            // Create and write to the custom HTML report
            try (FileWriter writer = new FileWriter(outputPath)) {
                writer.write("<html><head><title>JUnit Test Report</title></head><body>");
                writer.write("<h1>JUnit Test Report</h1>");
                writer.write("<table border='1'><tr><th>Test Case</th><th>Status</th><th>Time</th></tr>");

                for (int i = 0; i < nList.getLength(); i++) {
                    Node nNode = nList.item(i);
                    if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element eElement = (Element) nNode;
                        String testName = eElement.getAttribute("name");
                        String status = eElement.hasAttribute("status") ? eElement.getAttribute("status") : "Passed";
                        String time = eElement.getAttribute("time");

                        writer.write("<tr>");
                        writer.write("<td>" + testName + "</td>");
                        writer.write("<td>" + status + "</td>");
                        writer.write("<td>" + time + "</td>");
                        writer.write("</tr>");
                    }
                }
                writer.write("</table></body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
