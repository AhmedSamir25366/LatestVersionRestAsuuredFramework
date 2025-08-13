package extractors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JsonDataExtractor {

    // Generic method to read data from a JSON file and return either a single object or a List of objects
    public static <T> Object extractDataFromJson(String jsonFilePath, Class<T> type) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(new File(jsonFilePath));

        // Check if the JSON root is an array or a single object
        if (rootNode.isArray()) {
            // If it's an array, convert it into a list of objects
            return objectMapper.readValue(rootNode.toString(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, type));
        } else {
            // If it's a single object, directly convert it into the object type
            return objectMapper.treeToValue(rootNode, type);
        }
    }
}