package dao;
import database.DatabaseUtils;
import models.pojos.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;


public class ProductDao {


    // Method to fetch a random or default product data from the database using a different criterion (e.g., category)
    public Optional<Product> getProductDataFromDB() throws Exception {
        String sqlQuery = "SELECT product_name, product_description, price, quantity, category, image_url, sku " +
                "FROM products LIMIT 1";  // Retrieve one product, any valid one

        Product product = null;

        // Establish a connection using the DatabaseUtils class
        try (Connection connection = DatabaseUtils.openConnection();
             PreparedStatement stmt = connection.prepareStatement(sqlQuery)) {

            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    // Map the result set to Product object
                    product = new Product();
                    product.setProductName(resultSet.getString("product_name"));
                    product.setProductDescription(resultSet.getString("product_description"));
                    product.setPrice(resultSet.getDouble("price"));
                    product.setQuantity(resultSet.getInt("quantity"));
                    product.setCategory(resultSet.getString("category"));
                    product.setImageUrl(resultSet.getString("image_url"));
                    product.setSku(resultSet.getString("sku"));
                }
            }
        }

        // Return the Product object wrapped in Optional (can be null if no product found)
        return Optional.ofNullable(product);
    }
}