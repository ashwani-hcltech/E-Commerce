package com.practice.demo.controller;

import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.service.OrderService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderHistoryControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderHistoryController orderHistoryController;

    private UserDetails userDetails;
    private List<OrderDetailDto> orderList;

    @BeforeEach
    public void setUp() {
        userDetails = new User("user@example.com", "password", new ArrayList<>());

        orderList = new ArrayList<>();
        OrderDetailDto order1 = new OrderDetailDto();
        order1.setOrderId(1L);

        OrderDetailDto order2 = new OrderDetailDto();
        order2.setOrderId(2L);

        orderList.add(order1);
        orderList.add(order2);
    }

    @Test
    public void testGetOrderHistorySuccess() {
        when(orderService.getOrderHistory("user@example.com")).thenReturn(orderList);

        ResponseEntity<?> response = orderHistoryController.getOrderHistory(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(orderService, times(1)).getOrderHistory("user@example.com");
    }

    @Test
    public void testGetOrderHistoryEmpty() {
        when(orderService.getOrderHistory("user@example.com")).thenReturn(new ArrayList<>());

        ResponseEntity<?> response = orderHistoryController.getOrderHistory(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetOrderHistoryException() {
        when(orderService.getOrderHistory("user@example.com"))
                .thenThrow(new RuntimeException("User not found"));

        ResponseEntity<?> response = orderHistoryController.getOrderHistory(userDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}

