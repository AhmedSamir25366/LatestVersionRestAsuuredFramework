package data.dataInjectorBasedApproach;
import models.pojos.Product;
import java.util.HashMap;
import java.util.Map;



public class ProductMapProvider {

    // Public method to generate a new product payload (Create Product)
    public static Product createProduct() {
        // Create a map to store data for the Product POJO
        Map<String, Object> productData = new HashMap<>();

        // Adding data to the map for creating a new product
        productData.put("productName", "Test Product");
        productData.put("productDescription", "This is a test product");
        productData.put("price", 29.99);
        productData.put("quantity", 10);
        productData.put("category", "Electronics");
        productData.put("sku", "TEST123");

        return new Product(
                (String) productData.get("productName"),
                (String) productData.get("productDescription"),
                (Double) productData.get("price"),
                (Integer) productData.get("quantity"),
                (String) productData.get("category"),
                (String) productData.get("sku")
        );
    }    // Create a Product using map data


    // Public method to generate an updated product payload (Update Product)
    public static Product updateProduct() {
        // Create a map to store data for the Product POJO
        Map<String, Object> productData = new HashMap<>();

        // Adding updated data to the map for updating the product
        productData.put("productName", "Updated Test Product");
        productData.put("productDescription", "This is an updated test product");
        productData.put("price", 39.99);
        productData.put("quantity", 15);
        productData.put("category", "Home Appliances");
        productData.put("sku", "TEST124");

        // Create a Product using map data
        return new Product(
                (String) productData.get("productName"),
                (String) productData.get("productDescription"),
                (Double) productData.get("price"),
                (Integer) productData.get("quantity"),
                (String) productData.get("category"),
                (String) productData.get("sku")
        );
    }
}
