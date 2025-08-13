package models.dtos;

import enums.PaymentMethod;
import enums.PaymentStatus;

import java.time.LocalDateTime;

import java.time.LocalDateTime;

public class PaymentRequestDto {

    private String userId;           // User making the payment
    private String orderId;          // Associated order ID
    private PaymentMethod paymentMethod; // Payment method (e.g., Credit Card, PayPal)
    private double amount;           // Total amount to be paid
    private String currency;         // Currency (USD, EUR, etc.)
    private PaymentStatus paymentStatus; // Payment status (initial status, could be PENDING)
    private LocalDateTime paymentDate;   // Payment date (time when the payment request is made)

    // Constructors
    public PaymentRequestDto() {}

    public PaymentRequestDto(String userId, String orderId, PaymentMethod paymentMethod, double amount,
                             String currency, PaymentStatus paymentStatus, LocalDateTime paymentDate) {
        this.userId = userId;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.currency = currency;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
    }

    // Getters and Setters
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

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    @Override
    public String toString() {
        return "PaymentRequestDto{" +
                "userId='" + userId + '\'' +
                ", orderId='" + orderId + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentStatus=" + paymentStatus +
                ", paymentDate=" + paymentDate +
                '}';
    }
}
