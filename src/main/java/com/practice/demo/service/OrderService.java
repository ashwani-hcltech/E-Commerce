package com.practice.demo.service;

import com.practice.demo.dto.OrderDetailDto;


import java.util.List;

public interface OrderService {
    List<OrderDetailDto> getOrderHistory(String userEmail);
}
