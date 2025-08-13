package data.dataGeneratorBasedApproach;
import com.github.javafaker.Faker;
import models.dtos.ProductDto;


public class ProductFakerProvider {

    private Faker faker;

    // Constructor to initialize Faker instance
    public ProductFakerProvider() {
        faker = new Faker();
    }

    // Method to generate random ProductDto object
    public ProductDto generateRandomProduct() {
        String productName = faker.commerce().productName();
        String productDescription = faker.commerce().material() + " with " + faker.commerce().department() + " features";
        double price = Double.parseDouble(faker.commerce().price().replace(",", ""));  // Converts price to a valid double
        int quantity = faker.number().numberBetween(1, 100);
        String category = faker.commerce().department();
        String imageUrl = "http://example.com/" + faker.commerce().productName().replace(" ", "-").toLowerCase() + ".jpg";
        String sku = faker.code().asin(); // Random SKU like "GLAP123"

        // Return a ProductDto populated with fake data
        return new ProductDto(productName, productDescription, price, quantity, category, imageUrl, sku);
    }

    // You can add more methods to generate other types of data as needed
}

