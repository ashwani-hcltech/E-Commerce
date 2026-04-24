package com.practice.demo.service;

import com.practice.demo.dto.AddToCartRequest;
import com.practice.demo.dto.UpdateCartItemRequest;
import com.practice.demo.entity.*;
import com.practice.demo.repository.*;
import com.practice.demo.utility.CartResponse;
import com.practice.demo.utility.CartSummaryResponse;
import com.practice.demo.utility.CheckoutResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductsRepository productsRepository;

    @Mock
    private UserRegistrationRepo userRepository;

    @Mock
    private OrderRepository orderRepository;


    @InjectMocks
    private CartServiceImpl cartService;

    private UserRegistrationEntity user;
    private ProductsEntity product;
    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    public void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user123");
        user.setEmail("user@example.com");

        product = new ProductsEntity();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(100.0);

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
    }

    @Test
    public void testAddToCartSuccess() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(cartItem);

        String result = cartService.addToCart("user@example.com", request);

        assertEquals("Product added to cart successfully", result);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    public void testAddToCartUserNotFound() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            cartService.addToCart("user@example.com", request);
        });
    }

    @Test
    public void testAddToCartProductNotFound() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(999L);
        request.setQuantity(2);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            cartService.addToCart("user@example.com", request);
        });
    }

    @Test
    public void testAddToCartCreateNewCart() {
        AddToCartRequest request = new AddToCartRequest();
        request.setProductId(1L);
        request.setQuantity(2);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(productsRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(cartItem);

        String result = cartService.addToCart("user@example.com", request);

        assertEquals("Product added to cart successfully", result);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    public void testGetUserCartSuccess() {
        cart.getItems().add(cartItem);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.getUserCart("user@example.com");

        assertNotNull(response);
        assertEquals(1L, response.getCartId());
        assertEquals(1, response.getItems().size());
    }

    @Test
    public void testGetUserCartNotFound() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            cartService.getUserCart("user@example.com");
        });
    }

    @Test
    public void testRemoveCartItemSuccess() {
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        cartService.removeCartItem(1L, "user@example.com");

        verify(cartItemRepository, times(1)).delete(cartItem);
    }

    @Test
    public void testRemoveCartItemNotFound() {
        when(cartItemRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            cartService.removeCartItem(999L, "user@example.com");
        });
    }

    @Test
    public void testUpdateCartItemQuantitySuccess() {
        UpdateCartItemRequest request = new UpdateCartItemRequest();
        request.setItemId(1L);
        request.setQuantity(5);

        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(cartItem)).thenReturn(cartItem);

        cartService.updateCartItemQuantity(request, "user@example.com");

        assertEquals(5, cartItem.getQuantity());
        verify(cartItemRepository, times(1)).save(cartItem);
    }

    @Test
    public void testGetCartSummarySuccess() {
        cart.getItems().add(cartItem);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        CartSummaryResponse response = cartService.getCartSummary("user@example.com");

        assertNotNull(response);
    }
}

