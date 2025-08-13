package data.dataProviderBasedApproach;

import models.pojos.Product;
import org.testng.annotations.DataProvider;


public class ProductDataProvider {

    // DataProvider for creating a new product
    @DataProvider(name = "createProductData")
    public Object[][] createProductData() {
        return new Object[][] {
                {
                        new Product(
                                "Laptop",
                                "High-performance laptop",
                                1200.00,
                                10,
                                "Electronics",
                                "http://example.com/laptop.jpg",
                                "SKU12345"
                        )
                }
        };
    }

    // DataProvider for updating an existing product
    @DataProvider(name = "updateProductData")
    public Object[][] updateProductData() {
        return new Object[][] {
                {
                        new Product(
                                "Updated Laptop",
                                "Updated description",
                                1300.00,
                                15,
                                "Electronics",
                                "http://example.com/updated-laptop.jpg",
                                "SKU12345-UPDATE"
                        )
                }
        };
    }
}
