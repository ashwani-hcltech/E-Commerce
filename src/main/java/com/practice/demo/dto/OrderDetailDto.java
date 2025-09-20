package com.practice.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

public class OrderDetailDto {
    private Long orderId;
    private String userEmail;
    private LocalDateTime orderDate;
    private double totalAmount;
    private List<OrderItemDto> items;

    public OrderDetailDto() {
    }

    public OrderDetailDto(Long orderId, String userEmail, LocalDateTime orderDate, double totalAmount, List<OrderItemDto> items) {
        this.orderId = orderId;
        this.userEmail = userEmail;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.items = items;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }


    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }
}
