package com.practice.demo.service;

import com.practice.demo.dto.AddToCartRequest;
import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.dto.UpdateCartItemRequest;
import com.practice.demo.utility.CartResponse;
import com.practice.demo.utility.CartSummaryResponse;
import com.practice.demo.utility.CheckoutResponseDto;

public interface CartService {
    String addToCart(String userEmail, AddToCartRequest request);

    CartResponse getUserCart(String userEmail);

    void removeCartItem(Long itemId, String userEmail);

    void updateCartItemQuantity(UpdateCartItemRequest request, String userEmail);

    CartSummaryResponse getCartSummary(String userEmail);

    CheckoutResponseDto checkoutCart(String userEmail);

    OrderDetailDto getOrderDetails(Long orderId, String userEmail);

}
