package com.practice.demo.utility;

import java.util.List;

public class CartResponse {
    private Long cartId;
    private List<CartItemResponse> items;

    public CartResponse() {
    }

    public CartResponse(Long cartId, List<CartItemResponse> items) {
        this.cartId = cartId;
        this.items = items;
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponse> items) {
        this.items = items;
    }
}
