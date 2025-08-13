package extractors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;



public class XmlDataExtractor {

    private static final XmlMapper xmlMapper = new XmlMapper();

    /**
     * Method to extract and dynamically map XML file into any DTO type.
     * This method works with any DTO class, provided that the class fields match the XML structure.
     * @param xmlFile Path to the XML file.
     * @param dtoClass The DTO class type to map the XML data to.
     * @param <T> The type of the DTO class.
     * @return An instance of the DTO class with values populated from the XML file.
     * @throws IOException If there is an error reading the XML file.
     */
    public static <T> T extractDataFromXml(File xmlFile, Class<T> dtoClass) throws IOException {
        // Read XML as JsonNode using Jackson
        JsonNode rootNode = xmlMapper.readTree(xmlFile);

        // Create an instance of the DTO class using reflection
        T dto = createDTOInstance(dtoClass);

        // Iterate through all fields of the DTO and populate them dynamically
        for (Field field : dtoClass.getDeclaredFields()) {
            String fieldName = field.getName();
            String fieldValue = extractNodeValue(rootNode, fieldName);

            // Set the field value if found in XML and matches type
            if (fieldValue != null) {
                setFieldValue(dto, field, fieldValue);
            }
        }
        return dto;
    }

    /**
     * Helper method to create a new instance of the DTO class using reflection.
     * @param dtoClass The class type of the DTO.
     * @param <T> The type of the DTO.
     * @return A new instance of the DTO.
     */
    private static <T> T createDTOInstance(Class<T> dtoClass) {
        try {
            return dtoClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create DTO instance", e);
        }
    }

    /**
     * Helper method to extract the value of a node from the XML.
     * It assumes the node name matches the field name.
     * @param rootNode The root JSON node representing the XML data.
     * @param fieldName The field name to search for in XML.
     * @return The value of the XML node as a string, or null if not found.
     */
    private static String extractNodeValue(JsonNode rootNode, String fieldName) {
        JsonNode node = rootNode.path(fieldName);
        return node.isMissingNode() ? null : node.asText();
    }

    /**
     * Helper method to set the value of a field in the DTO using reflection.
     * @param dto The DTO object to set the field in.
     * @param field The field to set.
     * @param value The value to set.
     */
    private static <T> void setFieldValue(T dto, Field field, String value) {
        try {
            field.setAccessible(true);
            Class<?> fieldType = field.getType();

            if (fieldType == String.class) {
                field.set(dto, value);
            } else if (fieldType == int.class) {
                field.set(dto, Integer.parseInt(value));
            } else if (fieldType == boolean.class) {
                field.set(dto, Boolean.parseBoolean(value));
            } else if (fieldType == double.class) {
                field.set(dto, Double.parseDouble(value));
            } else {
                // Add more conversions here as needed
                System.out.println("Unsupported field type: " + fieldType.getName());
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to set field value", e);
        }
    }

    // Other methods to extract individual values, if necessary.
}
