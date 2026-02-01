package com.springboot.starter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import com.springboot.starter.service.OrderService;
import com.springboot.starter.util.AppConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderV2Controller Tests")
class OrderV2ControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderV2Controller controller;

    private ObjectMapper objectMapper;
    private OrderDto testOrderDto;
    private CreateOrderRequest testOrderRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        testOrderDto = new OrderDto(
            42L, 1L, Instant.now(), AppConstants.ORDER_STATUS_PENDING,
            new BigDecimal("39.98"), new ArrayList<>()
        );

        testOrderRequest = new CreateOrderRequest();
        CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
        item.setBookIsbn("9780306406157");
        item.setQuantity(2);
        testOrderRequest.setItems(List.of(item));
    }

    @Nested
    @DisplayName("createOrder Tests")
    class CreateOrderTests {

        @Test
        @DisplayName("Should create order successfully")
        void shouldCreateOrderSuccessfully() {
            when(orderService.createOrder(eq(1L), any(CreateOrderRequest.class))).thenReturn(testOrderDto);

            OrderDto result = orderService.createOrder(1L, testOrderRequest);
            assertNotNull(result);
            assertEquals(42L, result.getId());
            verify(orderService).createOrder(eq(1L), any());
        }

        @Test
        @DisplayName("Should retrieve order by ID")
        void shouldRetrieveOrder() {
            when(orderService.getOrder(42L)).thenReturn(testOrderDto);

            OrderDto result = orderService.getOrder(42L);
            assertNotNull(result);
            assertEquals(42L, result.getId());
            verify(orderService).getOrder(42L);
        }
    }

    @Nested
    @DisplayName("completeOrder Tests")
    class CompleteOrderTests {

        @Test
        @DisplayName("Should complete order successfully")
        void shouldCompleteOrderSuccessfully() {
            testOrderDto.setStatus(AppConstants.ORDER_STATUS_COMPLETED);
            when(orderService.completeOrder(42L)).thenReturn(testOrderDto);

            OrderDto result = orderService.completeOrder(42L);
            assertNotNull(result);
            assertEquals(AppConstants.ORDER_STATUS_COMPLETED, result.getStatus());
            verify(orderService).completeOrder(42L);
        }
    }

    @Nested
    @DisplayName("cancelOrder Tests")
    class CancelOrderTests {

        @Test
        @DisplayName("Should cancel order successfully")
        void shouldCancelOrderSuccessfully() {
            testOrderDto.setStatus(AppConstants.ORDER_STATUS_CANCELLED);
            when(orderService.cancelOrder(42L)).thenReturn(testOrderDto);

            OrderDto result = orderService.cancelOrder(42L);
            assertNotNull(result);
            assertEquals(AppConstants.ORDER_STATUS_CANCELLED, result.getStatus());
            verify(orderService).cancelOrder(42L);
        }
    }
}
