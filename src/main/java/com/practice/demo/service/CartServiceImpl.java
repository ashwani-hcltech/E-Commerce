package com.practice.demo.service;

import com.practice.demo.dto.*;
import com.practice.demo.entity.*;
import com.practice.demo.repository.*;
import com.practice.demo.utility.CartItemResponse;
import com.practice.demo.utility.CartResponse;
import com.practice.demo.utility.CartSummaryResponse;
import com.practice.demo.utility.CheckoutResponseDto;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductsRepository productsRepository;
    private final UserRegistrationRepo userRepository;
    private final OrderRepository orderRepository;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository, ProductsRepository productsRepository, UserRegistrationRepo userRepository, OrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productsRepository = productsRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public String addToCart(String userEmail, AddToCartRequest request) {

        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        ProductsEntity product = productsRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem existingItem = cartItemRepository.findByCartAndProduct(cart, product).orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            cartItemRepository.save(newItem);
        }

        return "Product added to cart successfully";
    }

    @Override
    public CartResponse getUserCart(String userEmail) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItemResponse> itemResponses = cart.getItems().stream().map(item -> {
            CartItemResponse dto = new CartItemResponse();
            dto.setItemId(item.getId());
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setPrice(item.getProduct().getPrice());
            dto.setQuantity(item.getQuantity());
            return dto;
        }).toList();

        CartResponse cartResponse = new CartResponse();
        cartResponse.setCartId(cart.getId());
        cartResponse.setItems(itemResponses);
        return cartResponse;
    }

    @Override
    public void removeCartItem(Long itemId, String userEmail) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Optional: check if item belongs to user's cart
        if (!item.getCart().getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Access denied");
        }

        cartItemRepository.delete(item);
    }

    @Override
    public void updateCartItemQuantity(UpdateCartItemRequest request, String userEmail) {
        CartItem item = cartItemRepository.findById(request.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (!item.getCart().getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Access denied");
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
    }


    @Override
    public CartSummaryResponse getCartSummary(String userEmail) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCart(cart);

        List<CartSummaryItemDto> summaryItems = new ArrayList<>();
        double totalAmount = 0;

        for (CartItem item : cartItems) {
            CartSummaryItemDto dto = new CartSummaryItemDto();
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setPrice(item.getProduct().getPrice());
            dto.setQuantity(item.getQuantity());
            double itemTotal = item.getProduct().getPrice() * item.getQuantity();
            dto.setTotalPrice(itemTotal);
            totalAmount += itemTotal;
            summaryItems.add(dto);
        }

        CartSummaryResponse response = new CartSummaryResponse();
        response.setItems(summaryItems);
        response.setTotalAmount(totalAmount);

        return response;
    }

    @Override
    public CheckoutResponseDto checkoutCart(String userEmail) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart has no items to checkout");
        }

        // Calculate total
        double totalAmount = 0;
        for (CartItem item : cartItems) {
            totalAmount += item.getProduct().getPrice() * item.getQuantity();
        }

        // payment dummy logic
        String paymentStatus = "SUCCESS";

        // Create order
        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        OrderEntity savedOrder = orderRepository.save(order);

        // Clear cart
        cartItemRepository.deleteAll(cartItems);

        // Prepare response
        CheckoutResponseDto response = new CheckoutResponseDto();
        response.setOrderId(String.valueOf(savedOrder.getId()));
        response.setAmountPaid(totalAmount);
        response.setPaymentStatus(paymentStatus);
        response.setTimestamp(LocalDateTime.now());


        return response;
    }

    @Override
    public OrderDetailDto getOrderDetails(Long orderId, String userEmail) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Validate ownership
        if (!order.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Access denied: This order doesn't belong to you.");
        }

        List<OrderItemDto> itemDto = new ArrayList<>();
        double total = 0;

        for (OrderItem item : order.getItems()) {
            OrderItemDto dto = new OrderItemDto();
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setImageUrl(item.getProduct().getImageUrl());
            dto.setPrice(item.getProduct().getPrice());
            dto.setQuantity(item.getQuantity());

            double itemTotal = item.getProduct().getPrice() * item.getQuantity();
            dto.setTotalPrice(itemTotal);
            total += itemTotal;

            itemDto.add(dto);
        }

        OrderDetailDto orderDto = new OrderDetailDto();
        orderDto.setOrderId(order.getId());
        orderDto.setUserEmail(userEmail);
        orderDto.setOrderDate(order.getOrderDate());
        orderDto.setItems(itemDto);
        orderDto.setTotalAmount(total);

        return orderDto;
    }
}
