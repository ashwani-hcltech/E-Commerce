package com.practice.demo.controller;

import com.practice.demo.dto.AddToCartRequest;
import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.dto.UpdateCartItemRequest;
import com.practice.demo.service.CartService;
import com.practice.demo.utility.CartResponse;
import com.practice.demo.utility.CartSummaryResponse;
import com.practice.demo.utility.CheckoutResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartControllerTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartController cartController;

    private UserDetails userDetails;

    @BeforeEach
    public void setUp() {
        userDetails = new User("user@example.com", "password", new ArrayList<>());
    }

    @Test
    public void testAddToCartSuccess() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(cartService.addToCart("user@example.com", request))
                .thenReturn("Product added to cart successfully");

        ResponseEntity<?> response = cartController.addToCart(request, userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).addToCart("user@example.com", request);
    }

    @Test
    public void testAddToCartProductNotFound() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(999L);
        request.setQuantity(1);

        when(cartService.addToCart("user@example.com", request))
                .thenThrow(new RuntimeException("Product not found"));

        ResponseEntity<?> response = cartController.addToCart(request, userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testGetCartSuccess() {
        CartResponse cartResponse = new CartResponse();
        cartResponse.setCartId(1L);

        when(cartService.getUserCart("user@example.com")).thenReturn(cartResponse);

        ResponseEntity<?> response = cartController.getCart(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).getUserCart("user@example.com");
    }

    @Test
    public void testGetCartUserNotFound() {
        when(cartService.getUserCart("user@example.com"))
                .thenThrow(new RuntimeException("User not found"));

        ResponseEntity<?> response = cartController.getCart(userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testDeleteCartItemSuccess() {
        doNothing().when(cartService).removeCartItem(1L, "user@example.com");

        ResponseEntity<?> response = cartController.deleteCartItem(1L, userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).removeCartItem(1L, "user@example.com");
    }

    @Test
    public void testDeleteCartItemNotFound() {
        doThrow(new RuntimeException("Item not found"))
                .when(cartService).removeCartItem(999L, "user@example.com");

        ResponseEntity<?> response = cartController.deleteCartItem(999L, userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testUpdateCartItemSuccess() {
        UpdateCartItemRequest request = new UpdateCartItemRequest();
        request.setItemId(1L);
        request.setQuantity(5);

        doNothing().when(cartService).updateCartItemQuantity(request, "user@example.com");

        ResponseEntity<?> response = cartController.updateCartItem(request, userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).updateCartItemQuantity(request, "user@example.com");
    }

    @Test
    public void testGetCartSummarySuccess() {
        CartSummaryResponse summaryResponse = new CartSummaryResponse();
        summaryResponse.setTotalAmount(1000.0);

        when(cartService.getCartSummary("user@example.com")).thenReturn(summaryResponse);

        ResponseEntity<?> response = cartController.getCartSummary(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).getCartSummary("user@example.com");
    }

    @Test
    public void testCheckoutSuccess() {
        CheckoutResponseDto checkoutResponse = new CheckoutResponseDto();
        checkoutResponse.setOrderId("123");

        when(cartService.checkoutCart("user@example.com")).thenReturn(checkoutResponse);

        ResponseEntity<?> response = cartController.checkout(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).checkoutCart("user@example.com");
    }

    @Test
    public void testCheckoutCartEmpty() {
        when(cartService.checkoutCart("user@example.com"))
                .thenThrow(new RuntimeException("Cart is empty"));

        ResponseEntity<?> response = cartController.checkout(userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testGetOrderDetailSuccess() {
        OrderDetailDto orderDetail = new OrderDetailDto();
        orderDetail.setOrderId(123L);

        when(cartService.getOrderDetails(123L, "user@example.com")).thenReturn(orderDetail);

        ResponseEntity<?> response = cartController.getOrderDetail(123L, userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartService, times(1)).getOrderDetails(123L, "user@example.com");
    }

    @Test
    public void testGetOrderDetailNotFound() {
        when(cartService.getOrderDetails(999L, "user@example.com"))
                .thenThrow(new RuntimeException("Order not found"));

        ResponseEntity<?> response = cartController.getOrderDetail(999L, userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}

