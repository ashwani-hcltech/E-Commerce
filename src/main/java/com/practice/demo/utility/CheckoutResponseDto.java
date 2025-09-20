package com.practice.demo.utility;

import java.time.LocalDateTime;

public class CheckoutResponseDto {
    private String orderId;
    private double amountPaid;
    private String paymentStatus;
    private LocalDateTime timestamp;

    public CheckoutResponseDto() {
    }

    public CheckoutResponseDto(String orderId, double amountPaid, String paymentStatus, LocalDateTime timestamp) {
        this.orderId = orderId;
        this.amountPaid = amountPaid;
        this.paymentStatus = paymentStatus;
        this.timestamp = timestamp;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
