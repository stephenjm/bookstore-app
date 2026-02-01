package com.springboot.starter.service;

import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderDto createOrder(Long userId, CreateOrderRequest request);
    OrderDto getOrder(Long orderId);
    Page<OrderDto> getUserOrders(Long userId, Pageable pageable);
    OrderDto completeOrder(Long orderId);
    OrderDto cancelOrder(Long orderId);
}
