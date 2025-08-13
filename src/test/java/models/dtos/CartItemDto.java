package models.dtos;

public class CartItemDto {

    private String productId;     // ID of the product being added to the cart
    private int quantity;         // Quantity of the product
    private double price;         // Price of the product (to handle price at the time of adding to cart)
    private String productName;   // Optional: Name of the product for display purposes
    private String productImage;  // Optional: Image URL of the product (for UI purposes)

    // Constructor for CartItemDto
    public CartItemDto(String productId, int quantity, double price, String productName, String productImage) {
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.productName = productName;
        this.productImage = productImage;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }
}
