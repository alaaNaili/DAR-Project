package common.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String paymentId;
    private String userId;
    private double amount;
    private PaymentStatus status;
    private java.time.LocalDateTime timestamp;
    private String transactionRef;

    public Payment(String userId, double amount) {
        this.paymentId = java.util.UUID.randomUUID().toString();
        this.userId = userId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.timestamp = java.time.LocalDateTime.now();
    }

    public boolean processPayment() {
        this.status = PaymentStatus.COMPLETED;
        this.transactionRef = "TXN-" + System.currentTimeMillis();
        return true;
    }

    public boolean refund() {
        if (status == PaymentStatus.COMPLETED) {
            this.status = PaymentStatus.REFUNDED;
            return true;
        }
        return false;
    }

    public String getPaymentId() { return paymentId; }
    public String getUserId() { return userId; }
    public double getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public java.time.LocalDateTime getTimestamp() { return timestamp; }
    public String getTransactionRef() { return transactionRef; }
}