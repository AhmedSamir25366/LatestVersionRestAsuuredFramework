package utils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;



/*
This class is not necessary,
I implemented it only to separate dataConfigurationDrivenTesting
from the Configs package

 */
public class ProductUtil {

    private static ProductUtil instance; // Singleton instance

    private Properties createProductProperties;
    private Properties updateProductProperties;

    // Private constructor to prevent instantiation from other classes
    private ProductUtil() {
        try {
            // Load product properties
            createProductProperties = loadProperties("src/test/resources/create_product.properties");
            updateProductProperties = loadProperties("src/test/resources/update_product.properties");
        } catch (IOException e) {
            e.printStackTrace(); // Handle the exception as needed
        }
    }

    // Singleton pattern to get instance of the loader
    public static ProductUtil getInstance() {
        if (instance == null) {
            synchronized (ProductUtil.class) {
                if (instance == null) {
                    instance = new ProductUtil();
                }
            }
        }
        return instance;
    }

    // Load properties from a given file path
    private Properties loadProperties(String filePath) throws IOException {
        Properties properties = new Properties();
        try (FileInputStream inputStream = new FileInputStream(filePath)) {
            properties.load(inputStream);
        }
        return properties;
    }

    // Methods for Create Product properties dynamically pulled from create_product.properties
    public String getCreateProductProperty(String key) {
        return createProductProperties.getProperty(key);
    }

    // Methods for Update Product properties dynamically pulled from update_product.properties
    public String getUpdateProductProperty(String key) {
        return updateProductProperties.getProperty(key);
    }
}
