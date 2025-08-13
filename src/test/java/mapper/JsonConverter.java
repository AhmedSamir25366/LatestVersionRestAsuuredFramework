package mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;



public class JsonConverter {

    // Singleton instance of ObjectMapper for thread safety
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Private constructor to prevent instantiation
    private JsonConverter() {}

    /**
     * Convert a DTO object to JSON string.
     *
     * @param dto the DTO object to be serialized
     * @param <T> the type of the DTO
     * @return JSON string representation of the DTO
     * @throws JsonConverterException if there’s an error during serialization
     */
    public static <T> String fromDtoToJson(T dto) throws JsonConverterException {
        try {
            if (dto == null) {
                throw new IllegalArgumentException("DTO cannot be null");
            }
            return objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            throw new JsonConverterException("Error converting DTO to JSON", e);
        }
    }

    /**
     * Convert JSON string to a DTO object.
     *
     * @param json the JSON string to be deserialized
     * @param clazz the class type of the DTO
     * @param <T> the type of the DTO
     * @return the DTO object
     * @throws JsonConverterException if there’s an error during deserialization
     */
    public static <T> T fromJsonToDto(String json, Class<T> clazz) throws JsonConverterException {
        try {
            if (json == null || json.isEmpty()) {
                throw new IllegalArgumentException("JSON string cannot be null or empty");
            }
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new JsonConverterException("Error converting JSON to DTO", e);
        }
    }

    // Custom exception class to wrap errors
    public static class JsonConverterException extends Exception {
        public JsonConverterException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
