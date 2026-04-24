package com.practice.demo.service;

import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.dto.OrderItemDto;
import com.practice.demo.entity.OrderEntity;
import com.practice.demo.entity.OrderItem;
import com.practice.demo.entity.ProductsEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UserRegistrationEntity user;
    private OrderEntity order;
    private ProductsEntity product;
    private OrderItem orderItem;

    @BeforeEach
    public void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user123");
        user.setEmail("user@example.com");

        product = new ProductsEntity();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(100.0);
        product.setImageUrl("http://example.com/image.jpg");

        orderItem = new OrderItem();
        orderItem.setId(1L);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);

        order = new OrderEntity();
        order.setId(1L);
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setItems(new ArrayList<>());
        order.getItems().add(orderItem);
        orderItem.setOrder(order);
    }

    @Test
    public void testGetOrderHistorySuccess() {
        List<OrderEntity> orders = new ArrayList<>();
        orders.add(order);

        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(orders);

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getOrderId());
        assertEquals("user@example.com", result.get(0).getUserEmail());
    }

    @Test
    public void testGetOrderHistoryEmpty() {
        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(new ArrayList<>());

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetOrderHistoryMultipleOrders() {
        OrderEntity order2 = new OrderEntity();
        order2.setId(2L);
        order2.setUser(user);
        order2.setOrderDate(LocalDateTime.now());
        order2.setItems(new ArrayList<>());

        OrderItem orderItem2 = new OrderItem();
        orderItem2.setId(2L);
        orderItem2.setProduct(product);
        orderItem2.setQuantity(1);
        order2.getItems().add(orderItem2);

        List<OrderEntity> orders = new ArrayList<>();
        orders.add(order);
        orders.add(order2);

        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(orders);

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetOrderHistoryCalculatesTotalAmount() {
        List<OrderEntity> orders = new ArrayList<>();
        orders.add(order);

        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(orders);

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        // Expected total: product price (100) * quantity (2) = 200
        assertEquals(200.0, result.get(0).getTotalAmount());
    }

    @Test
    public void testGetOrderHistoryWithMultipleItems() {
        ProductsEntity product2 = new ProductsEntity();
        product2.setId(2L);
        product2.setName("Test Product 2");
        product2.setPrice(50.0);
        product2.setImageUrl("http://example.com/image2.jpg");

        OrderItem orderItem2 = new OrderItem();
        orderItem2.setId(2L);
        orderItem2.setProduct(product2);
        orderItem2.setQuantity(3);
        order.getItems().add(orderItem2);

        List<OrderEntity> orders = new ArrayList<>();
        orders.add(order);

        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(orders);

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        // Expected total: (100 * 2) + (50 * 3) = 350
        assertEquals(350.0, result.get(0).getTotalAmount());
        assertEquals(2, result.get(0).getItems().size());
    }

    @Test
    public void testGetOrderHistoryOrderItemMapping() {
        List<OrderEntity> orders = new ArrayList<>();
        orders.add(order);

        when(orderRepository.findByUserEmail("user@example.com")).thenReturn(orders);

        List<OrderDetailDto> result = orderService.getOrderHistory("user@example.com");

        assertNotNull(result);
        List<OrderItemDto> items = result.get(0).getItems();
        assertEquals(1, items.size());

        OrderItemDto itemDto = items.get(0);
        assertEquals(1L, itemDto.getProductId());
        assertEquals(100.0, itemDto.getPrice());
        assertEquals(2, itemDto.getQuantity());
        assertEquals(200.0, itemDto.getTotalPrice());
    }
}

