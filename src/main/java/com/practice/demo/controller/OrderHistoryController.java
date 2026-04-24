package com.practice.demo.controller;


import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.service.OrderService;
import com.practice.demo.utility.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderHistoryController {

    private final OrderService orderService;

    public OrderHistoryController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<OrderDetailDto>>> getOrderHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<OrderDetailDto> orderHistory = orderService.getOrderHistory(userDetails.getUsername());
            return ResponseEntity.ok(new ApiResponse<>("Order history fetched", true, orderHistory));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }
}
