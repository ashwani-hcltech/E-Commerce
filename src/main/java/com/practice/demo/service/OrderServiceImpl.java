package com.practice.demo.service;

import com.practice.demo.dto.OrderDetailDto;
import com.practice.demo.dto.OrderItemDto;
import com.practice.demo.entity.OrderEntity;
import com.practice.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public List<OrderDetailDto> getOrderHistory(String userEmail) {
        List<OrderEntity> orders = orderRepository.findByUserEmail(userEmail);

        return orders.stream().map(order -> {
            List<OrderItemDto> items = order.getItems().stream().map(item ->
                    new OrderItemDto(
                            item.getProduct().getId(),
                            item.getProduct().getImageUrl(),
                            item.getProduct().getName(), // product name, not image again
                            item.getProduct().getPrice(),
                            item.getQuantity(),
                            item.getProduct().getPrice() * item.getQuantity()
                    )
            ).collect(Collectors.toList());

            double totalAmount = items.stream()
                    .mapToDouble(OrderItemDto::getTotalPrice)
                    .sum();

            return new OrderDetailDto(
                    order.getId(),
                    order.getUser().getEmail(),  // fixed: get email from UserRegistrationEntity
                    order.getOrderDate(),
                    totalAmount,
                    items
            );
        }).collect(Collectors.toList());
    }
}
