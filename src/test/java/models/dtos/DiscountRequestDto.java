package models.dtos;

public class DiscountRequestDto {

    private String orderId;          // Order ID to apply discount on
    private double discountAmount;   // Discount amount
    private String discountCode;     // Discount code (e.g., "SUMMER2025")
    private String userId;           // User ID (who is applying the discount)

    // Constructors
    public DiscountRequestDto() {}

    public DiscountRequestDto(String orderId, double discountAmount, String discountCode, String userId) {
        this.orderId = orderId;
        this.discountAmount = discountAmount;
        this.discountCode = discountCode;
        this.userId = userId;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "DiscountRequestDto{" +
                "orderId='" + orderId + '\'' +
                ", discountAmount=" + discountAmount +
                ", discountCode='" + discountCode + '\'' +
                ", userId='" + userId + '\'' +
                '}';
    }
}
