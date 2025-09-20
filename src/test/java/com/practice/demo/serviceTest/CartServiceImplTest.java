package com.practice.demo.serviceTest;


import com.practice.demo.dto.*;
import com.practice.demo.entity.*;
import com.practice.demo.repository.*;
import com.practice.demo.service.CartServiceImpl;
import com.practice.demo.utility.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductsRepository productsRepository;
    @Mock private UserRegistrationRepo userRepository;
    @Mock private OrderRepository orderRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private UserRegistrationEntity user;
    private ProductsEntity product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user1");
        user.setEmail("test@example.com");

        product = new ProductsEntity();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(1000.0);

        cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);
    }

    @Test
    void testAddToCart_NewItem() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.empty());

        String result = cartService.addToCart("test@example.com", request);

        assertEquals("Product added to cart successfully", result);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    void testAddToCart_ExistingItem() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(1);

        CartItem item = new CartItem();
        item.setId(5L);
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.of(item));

        String result = cartService.addToCart("test@example.com", request);

        assertEquals("Product added to cart successfully", result);
        verify(cartItemRepository).save(item);
        assertEquals(3, item.getQuantity());
    }

    @Test
    void testGetUserCart() {
        CartItem cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        cart.setItems(List.of(cartItem));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.getUserCart("test@example.com");

        assertEquals(cart.getId(), response.getCartId());
        assertEquals(1, response.getItems().size());
        assertEquals("Laptop", response.getItems().get(0).getProductName());
    }

    @Test
    void testRemoveCartItem_Success() {
        CartItem item = new CartItem();
        item.setId(5L);
        item.setCart(cart);
        item.setProduct(product);

        when(cartItemRepository.findById(5L)).thenReturn(Optional.of(item));

        cartService.removeCartItem(5L, "test@example.com");

        verify(cartItemRepository).delete(item);
    }

    @Test
    void testUpdateCartItemQuantity() {
        CartItem item = new CartItem();
        item.setId(2L);
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);

        UpdateCartItemRequest request = new UpdateCartItemRequest();
        request.setItemId(2L);
        request.setQuantity(5);

        when(cartItemRepository.findById(2L)).thenReturn(Optional.of(item));

        cartService.updateCartItemQuantity(request, "test@example.com");

        assertEquals(5, item.getQuantity());
        verify(cartItemRepository).save(item);
    }

    @Test
    void testGetCartSummary() {
        CartItem item = new CartItem();
        item.setId(1L);
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(3);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCart(cart)).thenReturn(List.of(item));

        CartSummaryResponse response = cartService.getCartSummary("test@example.com");

        assertEquals(3000.0, response.getTotalAmount());
        assertEquals(1, response.getItems().size());
    }

    @Test
    void testCheckoutCart() {
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCart(cart)).thenReturn(List.of(item));
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(i -> {
            OrderEntity order = i.getArgument(0);
            order.setId(50L);
            return order;
        });

        CheckoutResponseDto response = cartService.checkoutCart("test@example.com");

        assertEquals("SUCCESS", response.getPaymentStatus());
        assertEquals(2000.0, response.getAmountPaid());
        assertNotNull(response.getOrderId());
        verify(cartItemRepository).deleteAll(List.of(item));
    }

    @Test
    void testGetOrderDetails() {
        OrderEntity order = new OrderEntity();
        order.setId(100L);
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());

        OrderItem orderItem = new OrderItem();
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        order.setItems(List.of(orderItem));

        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        OrderDetailDto result = cartService.getOrderDetails(100L, "test@example.com");

        assertEquals(100L, result.getOrderId());
        assertEquals(2000.0, result.getTotalAmount());
        assertEquals(1, result.getItems().size());
    }
}

