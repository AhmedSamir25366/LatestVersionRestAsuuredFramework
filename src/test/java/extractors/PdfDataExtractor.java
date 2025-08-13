package extractors;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;




/**
 * Utility class for extracting data from PDF files using Apache PDFBox.
 */


public class PdfDataExtractor {

    /**
     * Extracts text from all pages of a given PDF file.
     *
     * @param pdfFilePath Path to the PDF file.
     * @return A String containing the text extracted from the PDF file.
     * @throws IOException If there is an error reading the PDF file.
     */
    private static String extractTextFromPDF(String pdfFilePath) throws IOException {
        PDDocument document = null;
        try {
            // Load the PDF document
            document = PDDocument.load(new File(pdfFilePath));

            // Create a PDFTextStripper object to extract text
            PDFTextStripper pdfStripper = new PDFTextStripper();

            // Extract text from the PDF
            return pdfStripper.getText(document);
        } finally {
            if (document != null) {
                document.close();
            }
        }
    }

    /**
     * Extracts dynamic data from a PDF file and populates any given DTO.
     *
     * @param pdfFilePath Path to the PDF file.
     * @param dtoClass    The class of the DTO to populate.
     * @return A populated DTO with data extracted from the PDF.
     * @throws Exception If there is an error during extraction or reflection.
     */
    public static <T> T extractDataFromPdf(String pdfFilePath, Class<T> dtoClass) throws Exception {
        // Extract raw text from the PDF
        String pdfText = extractTextFromPDF(pdfFilePath);

        // Create an instance of the DTO class
        T dto = dtoClass.getDeclaredConstructor().newInstance();

        // Loop through each field in the DTO class and populate them dynamically
        for (Field field : dtoClass.getDeclaredFields()) {
            // Make the field accessible if it's private
            field.setAccessible(true);

            // Extract the value for the field from the PDF text based on the field name
            String fieldValue = extractFieldData(pdfText, field.getName());

            // If the field is not null or empty, set the value dynamically
            if (fieldValue != null && !fieldValue.trim().isEmpty()) {
                // If the field is a boolean, set it as a boolean value
                if (field.getType() == boolean.class) {
                    field.set(dto, Boolean.parseBoolean(fieldValue));
                } else {
                    // Otherwise, set the field as the appropriate type
                    field.set(dto, fieldValue);
                }
            }
        }

        return dto;
    }

    /**
     * Extracts the value for a given field from the PDF text.
     *
     * @param pdfText  The extracted text from the PDF.
     * @param fieldName The name of the field to search for.
     * @return The extracted field value, or an empty string if not found.
     */
    private static String extractFieldData(String pdfText, String fieldName) {
        // Use regex to search for the field name followed by its value
        Pattern pattern = Pattern.compile(fieldName + "\\s*[:\\-\\s]*([\\w\\s@.]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(pdfText);

        // Return the field value if found, otherwise return an empty string
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return "";
    }


}

