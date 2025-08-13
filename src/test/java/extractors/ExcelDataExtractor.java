package extractors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;






public class ExcelDataExtractor {

    // Generic method to read data from Excel file and map to a List of DTOs
    public static <T> List<T> extractDataFromExcel(String excelFilePath, Class<T> type) throws IOException, ReflectiveOperationException {
        FileInputStream file = new FileInputStream(new File(excelFilePath));

        // Create Workbook instance for Excel
        Workbook workbook = new XSSFWorkbook(file);

        // Read the first sheet from the workbook
        Sheet sheet = workbook.getSheetAt(0);

        // List to hold all objects of type T (e.g., RegisterDTO)
        List<T> dataList = new ArrayList<>();

        // Iterate through all rows
        Iterator<Row> rowIterator = sheet.iterator();
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            // Skip header row (if present) - adjust based on your Excel file
            if (row.getRowNum() == 0) {
                continue; // Skip header row
            }

            // Create an instance of the DTO type using reflection
            T obj = type.getDeclaredConstructor().newInstance();

            // Iterate through the cells in each row (skip the first row which contains column headers)
            for (int i = 0; i < row.getPhysicalNumberOfCells(); i++) {
                // Get the cell and map it to corresponding DTO field using reflection
                Cell cell = row.getCell(i);
                String columnValue = getCellValue(cell);

                // Use the first row (header) to get the column name, and convert to lower case for case-insensitive matching
                String fieldName = sheet.getRow(0).getCell(i).getStringCellValue().trim().toLowerCase();

                // Set the field value in the DTO object
                setFieldValue(obj, fieldName, columnValue);
            }

            // Add the object to the list
            dataList.add(obj);
        }

        // Close the workbook and file input stream
        workbook.close();
        file.close();

        return dataList;
    }

    // Utility method to extract value from the cell
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    // Utility method to set field value in the DTO object using reflection
    private static <T> void setFieldValue(T obj, String fieldName, String fieldValue) throws ReflectiveOperationException {
        // Use reflection to find the appropriate setter for the field and set the value
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);

        // Check the field type and set the value accordingly
        if (field.getType() == String.class) {
            field.set(obj, fieldValue);
        } else if (field.getType() == double.class) {
            field.set(obj, Double.parseDouble(fieldValue));
        } else if (field.getType() == boolean.class) {
            field.set(obj, Boolean.parseBoolean(fieldValue));
        } else if (field.getType() == int.class) {
            field.set(obj, Integer.parseInt(fieldValue));
        }
        // Add more types as needed, for instance for Date fields if required.
    }
}
