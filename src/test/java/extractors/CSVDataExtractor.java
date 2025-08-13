package extractors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;



public class CSVDataExtractor {

    // Generic method to read data from a CSV file and map to a List of DTOs
    public static <T> List<T> extractDataFromCSV(String csvFilePath, Class<T> type) throws IOException, ReflectiveOperationException {
        // Create a BufferedReader and CSVParser
        FileReader fileReader = new FileReader(new File(csvFilePath));
        Iterable<CSVRecord> records = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(fileReader);

        // List to hold all objects of type T (e.g., ProductDTO)
        List<T> dataList = new ArrayList<>();

        // Iterate through all the CSV records
        for (CSVRecord record : records) {
            // Create an instance of the DTO type using reflection
            T obj = type.getDeclaredConstructor().newInstance();

            // Iterate over all columns in the CSV record
            for (String header : record.toMap().keySet()) {
                // Get the corresponding field value
                String columnValue = record.get(header);

                // Convert header to lowercase to match DTO field names (adjust as needed)
                String fieldName = header.toLowerCase();

                // Set the field value in the DTO object using reflection
                setFieldValue(obj, fieldName, columnValue);
            }

            // Add the object to the list
            dataList.add(obj);
        }

        // Close the file reader
        fileReader.close();

        return dataList;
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
        // Add more types as needed
    }
}
