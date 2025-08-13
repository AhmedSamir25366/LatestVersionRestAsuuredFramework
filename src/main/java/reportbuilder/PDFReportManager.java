package reportbuilder;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

import java.io.FileNotFoundException;

public class PDFReportManager {

    public void generatePDFReport(String testName, String status) {
        try {
            // Initialize the PdfWriter and PdfDocument
            PdfWriter writer = new PdfWriter("Test_Report.pdf");
            PdfDocument pdfDoc = new PdfDocument(writer);

            // Initialize the Document (for adding content)
            Document document = new Document(pdfDoc);

            // Add content to the PDF
            document.add(new Paragraph("Test Name: " + testName));
            document.add(new Paragraph("Status: " + status));

            // Close the document
            document.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
}