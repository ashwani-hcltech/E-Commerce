package com.practice.demo.utility;

import com.practice.demo.dto.CartSummaryItemDto;

import java.util.List;

public class CartSummaryResponse {
    private List<CartSummaryItemDto> items;
    private double totalAmount;

    public CartSummaryResponse() {
    }

    public CartSummaryResponse(List<CartSummaryItemDto> items, double totalAmount) {
        this.items = items;
        this.totalAmount = totalAmount;
    }

    public List<CartSummaryItemDto> getItems() {
        return items;
    }

    public void setItems(List<CartSummaryItemDto> items) {
        this.items = items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
