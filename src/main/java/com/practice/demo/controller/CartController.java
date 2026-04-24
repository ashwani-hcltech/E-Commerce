package com.practice.demo.controller;

import com.practice.demo.dto.AddToCartRequest;
import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.dto.UpdateCartItemRequest;
import com.practice.demo.utility.ApiResponse;
import com.practice.demo.service.CartService;
import com.practice.demo.utility.CartResponse;
import com.practice.demo.utility.CartSummaryResponse;
import com.practice.demo.utility.CheckoutResponseDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/api/v1/cart")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<String>> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            String message = cartService.addToCart(userDetails.getUsername(), request);
            return ResponseEntity.ok(new ApiResponse<>(message, true, null));
        } catch (RuntimeException e) {
            // Custom message for product not found or user not found
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Internal server error", false, null));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            CartResponse cartResponse = cartService.getUserCart(userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Cart fetched successfully", true, cartResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCartItem(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            cartService.removeCartItem(id, userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Item removed from cart", true, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<String>> updateCartItem(
            @RequestBody UpdateCartItemRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            cartService.updateCartItemQuantity(request, userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Quantity updated", true, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }


    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<CartSummaryResponse>> getCartSummary(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            CartSummaryResponse response = cartService.getCartSummary(userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Cart summary fetched", true, response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<CheckoutResponseDto>> checkout(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            CheckoutResponseDto response = cartService.checkoutCart(userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Checkout successful. Order placed!", true, response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<OrderDetailDto>> getOrderDetail(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            OrderDetailDto response = cartService.getOrderDetails(orderId, userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Order details fetched successfully", true, response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }
}
