package models.pojos;

public class Product {
    private String productName;
    private String productDescription;
    private Double price;
    private Integer quantity;
    private String category;
    private String imageUrl;  // Image URL for the product
    private String sku;       // Stock Keeping Unit

    // Default constructor (optional)
    public Product() {
        // This can be used for scenarios where you want to instantiate the object and set properties later
    }

    // Parameterized constructor to initialize all fields
    public Product(String productName, String productDescription, Double price, Integer quantity, String category, String imageUrl, String sku) {
        this.productName = productName;
        this.productDescription = productDescription;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
        this.imageUrl = imageUrl;
        this.sku = sku;
    }

    // Alternative constructor that does not include the imageUrl
    public Product(String productName, String productDescription, Double price, Integer quantity, String category, String sku) {
        this.productName = productName;
        this.productDescription = productDescription;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
        this.sku = sku;
        // You can set a default value for imageUrl here, e.g., ""
        this.imageUrl = ""; // or null, depending on your use case
    }

    // Getters and Setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    // Override toString() for better readability
    @Override
    public String toString() {
        return "Product{" +
                "productName='" + productName + '\'' +
                ", productDescription='" + productDescription + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", category='" + category + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", sku='" + sku + '\'' +
                '}';
    }
}
