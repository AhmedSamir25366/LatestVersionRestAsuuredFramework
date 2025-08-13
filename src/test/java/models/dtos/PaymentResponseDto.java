package models.dtos;

import enums.PaymentMethod;
import enums.PaymentStatus;

import java.time.LocalDateTime;

public class PaymentResponseDto {

    private String paymentId;        // Unique identifier for the payment
    private String userId;           // User making the payment
    private String orderId;          // Associated order ID
    private PaymentMethod paymentMethod; // Payment method (e.g., Credit Card, PayPal)
    private double amount;           // Total amount paid
    private String currency;         // Currency (USD, EUR, etc.)
    private PaymentStatus paymentStatus; // Status of the payment (e.g., Pending, Completed)
    private String transactionId;    // Unique transaction identifier from payment processor
    private LocalDateTime paymentDate;   // Payment date (when the payment was processed)
    private String message;          // Any additional message (success or failure)

    // Constructors
    public PaymentResponseDto() {}

    public PaymentResponseDto(String paymentId, String userId, String orderId, PaymentMethod paymentMethod,
                              double amount, String currency, PaymentStatus paymentStatus,
                              String transactionId, LocalDateTime paymentDate, String message) {
        this.paymentId = paymentId;
        this.userId = userId;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.currency = currency;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.paymentDate = paymentDate;
        this.message = message;
    }

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "PaymentResponseDto{" +
                "paymentId='" + paymentId + '\'' +
                ", userId='" + userId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentStatus=" + paymentStatus +
                ", transactionId='" + transactionId + '\'' +
                ", paymentDate=" + paymentDate +
                ", message='" + message + '\'' +
                '}';
    }
}
