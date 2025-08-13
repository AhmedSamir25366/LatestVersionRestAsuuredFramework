package models.dtos;

public class OrderItemDto {

    private String productId;     // Unique ID of the product in the order
    private int quantity;         // Quantity of the product in the order
    private double price;         // Price of a single unit of the product
    private String productName;   // Name of the product (for display purposes)
    private String productImage;  // Image URL for the product (optional, for UI purposes)
    private double totalPrice;    // Total price for this item (quantity * price)

    // Constructor for OrderItemDto
    public OrderItemDto(String productId, int quantity, double price, String productName, String productImage) {
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.productName = productName;
        this.productImage = productImage;
        this.totalPrice = quantity * price;  // Calculating total price automatically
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
        updateTotalPrice();  // Recalculate total price whenever price is updated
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

    public double getTotalPrice() {
        return totalPrice;
    }

    private void updateTotalPrice() {
        this.totalPrice = this.quantity * this.price;
    }
}
