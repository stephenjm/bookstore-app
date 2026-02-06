package com.springboot.starter.controller;

import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import com.springboot.starter.service.OrderService;
import com.springboot.starter.util.AppConstants;
import com.springboot.starter.util.AuthenticationHelper;
import com.springboot.starter.util.PageResponseBuilder;
import com.springboot.starter.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v2/orders")
public class OrderV2Controller {

    private final OrderService orderService;
    private final AuthenticationHelper authenticationHelper;

    public OrderV2Controller(OrderService orderService, AuthenticationHelper authenticationHelper) {
        this.orderService = orderService;
        this.authenticationHelper = authenticationHelper;
    }

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        OrderDto order = orderService.createOrder(userId, request);
        return ResponseEntity.status(201).body(order);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Long orderId, Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        OrderDto order = orderService.getOrder(orderId);
        
        // Authorization check: User can only access their own orders
        if (!order.getUserId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized to access this order");
        }
        
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<?> getUserOrders(
            Pageable pageable,
            Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);

        Pageable normalized = PaginationUtils.normalizePage(pageable);
        Page<OrderDto> page = orderService.getUserOrders(userId, normalized);

        return PageResponseBuilder.buildPageResponse(page);
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<OrderDto> completeOrder(@PathVariable Long orderId, Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        OrderDto order = orderService.getOrder(orderId);
        
        // Authorization check: User can only complete their own orders
        if (!order.getUserId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized to complete this order");
        }
        
        return ResponseEntity.ok(orderService.completeOrder(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable Long orderId, Authentication authentication) {
        Long userId = authenticationHelper.getUserIdFromAuthentication(authentication);
        OrderDto order = orderService.getOrder(orderId);
        
        // Authorization check: User can only cancel their own orders
        if (!order.getUserId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized to cancel this order");
        }
        
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }
}
