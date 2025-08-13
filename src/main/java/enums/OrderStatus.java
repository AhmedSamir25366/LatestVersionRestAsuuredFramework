package enums;

public enum OrderStatus {
    PENDING("Pending"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    IN_PROGRESS("In Progress"),
    RETURNED("Returned");

    private final String description;

    // Constructor to initialize the description of each order status
    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
