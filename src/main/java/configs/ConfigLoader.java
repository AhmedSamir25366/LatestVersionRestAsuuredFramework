package configs;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class ConfigLoader {

    private static ConfigLoader instance; // Singleton instance

    private Properties environmentsProperties;
    private Properties featureFlagsProperties;
    private Properties logsProperties;
    private Properties retriesProperties;
    private Properties apiVersionsProperties;



    // Private constructor to prevent instantiation from other classes
    private ConfigLoader() {
        try {
            // Load properties files from the resources folder
            environmentsProperties = loadProperties("src/test/resources/environments.properties");
            featureFlagsProperties = loadProperties("src/test/resources/flags.properties");
            logsProperties = loadProperties("src/test/resources/logs.properties");
            retriesProperties = loadProperties("src/test/resources/retries.properties");
            apiVersionsProperties = loadProperties("src/test/resources/versions.properties");

        } catch (IOException e) {
            e.printStackTrace(); // Handle the exception as needed
        }
    }



    // Get instance method (Singleton pattern)
    public static ConfigLoader getInstance() {
        if (instance == null) {
            synchronized (ConfigLoader.class) {
                if (instance == null) {
                    instance = new ConfigLoader();
                }
            }
        }
        return instance;
    }



    // Load properties from a file
    private Properties loadProperties(String filePath) throws IOException {
        Properties properties = new Properties();
        try (FileInputStream inputStream = new FileInputStream(filePath)) {
            properties.load(inputStream);
        }
        return properties;
    }



    // Generic getProperty method (Handles different property files)
    public String getProperty(String key, String fileType) {
        switch (fileType.toLowerCase()) {
            case "environments":
                return environmentsProperties.getProperty(key);
            case "featureflags":
                return featureFlagsProperties.getProperty(key);
            case "logs":
                return logsProperties.getProperty(key);
            case "retries":
                return retriesProperties.getProperty(key);
            case "apiversions":
                return apiVersionsProperties.getProperty(key);
            default:
                throw new IllegalArgumentException("Unknown property file type: " + fileType);
        }
    }



    // Getter method to return logsProperties as a Map
    public static Map<String, Object> getLogsConfig() {
        // Create a Map to hold the log level configuration
        Map<String, Object> logLevels = new HashMap<>();

        // Populate the map with the values from the logsProperties
        if (getInstance().logsProperties != null) {
            for (String key : getInstance().logsProperties.stringPropertyNames()) {
                logLevels.put(key, Boolean.parseBoolean(getInstance().logsProperties.getProperty(key)));
            }
        }

        return logLevels;
    }



    // Get integer property with fallback default value
    public int getIntProperty(String key, String fileType, int defaultValue) {
        String property = getProperty(key, fileType);
        return (property != null && !property.isEmpty()) ? Integer.parseInt(property) : defaultValue;
    }

    // Getter methods for each property file
    public Properties getEnvironmentsProperties() {
        return environmentsProperties;
    }

    public Properties getFeatureFlagsProperties() {
        return featureFlagsProperties;
    }

    public Properties getLogsProperties() {
        return logsProperties;
    }

    public Properties getRetriesProperties() {
        return retriesProperties;
    }

    public Properties getApiVersionsProperties() {
        return apiVersionsProperties;
    }



}
