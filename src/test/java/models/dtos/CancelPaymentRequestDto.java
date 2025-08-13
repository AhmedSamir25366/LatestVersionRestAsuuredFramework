package models.dtos;

public class CancelPaymentRequestDto {

    private String paymentId;  // Payment ID to be canceled

    // Constructor
    public CancelPaymentRequestDto(String paymentId) {
        this.paymentId = paymentId;
    }

    // Getter and Setter
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
}
