package com.springboot.starter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import com.springboot.starter.service.OrderService;
import com.springboot.starter.util.AuthenticationHelper;
import com.springboot.starter.util.AppConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderV2Controller.class)
@DisplayName("OrderV2Controller Tests")
class OrderV2ControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private AuthenticationHelper authenticationHelper;

    private OrderDto testOrderDto;
    private CreateOrderRequest testOrderRequest;

    @BeforeEach
    void setUp() {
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
    @DisplayName("POST /v2/orders Tests")
    class CreateOrderTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should create order successfully")
        void shouldCreateOrderSuccessfully() throws Exception {
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(orderService.createOrder(eq(1L), any(CreateOrderRequest.class))).thenReturn(testOrderDto);

            mockMvc.perform(post("/v2/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testOrderRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(42))
                    .andExpect(jsonPath("$.status").value("PENDING"));

            verify(orderService).createOrder(eq(1L), any());
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(post("/v2/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testOrderRequest)))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /v2/orders/{orderId} Tests")
    class GetOrderTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should retrieve order successfully")
        void shouldGetOrderSuccessfully() throws Exception {
            when(orderService.getOrder(42L)).thenReturn(testOrderDto);

            mockMvc.perform(get("/v2/orders/42"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(42))
                    .andExpect(jsonPath("$.userId").value(1));

            verify(orderService).getOrder(42L);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(get("/v2/orders/42"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /v2/orders Tests")
    class GetUserOrdersTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should return paginated user orders")
        void shouldGetUserOrders() throws Exception {
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            Page<OrderDto> page = new PageImpl<>(List.of(testOrderDto), PageRequest.of(0, 10), 1);
            when(orderService.getUserOrders(eq(1L), any())).thenReturn(page);

            mockMvc.perform(get("/v2/orders")
                    .param("page", "0")
                    .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].id").value(42))
                    .andExpect(jsonPath("$.page.totalElements").value(1));

            verify(orderService).getUserOrders(eq(1L), any());
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(get("/v2/orders"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /v2/orders/{orderId}/complete Tests")
    class CompleteOrderTests {

        @Test
        @WithMockUser(username = "admin", roles = "ADMIN")
        @DisplayName("Should complete order successfully")
        void shouldCompleteOrderSuccessfully() throws Exception {
            testOrderDto.setStatus(AppConstants.ORDER_STATUS_COMPLETED);
            when(orderService.completeOrder(42L)).thenReturn(testOrderDto);

            mockMvc.perform(post("/v2/orders/42/complete"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("COMPLETED"));

            verify(orderService).completeOrder(42L);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(post("/v2/orders/42/complete"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /v2/orders/{orderId}/cancel Tests")
    class CancelOrderTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should cancel order successfully")
        void shouldCancelOrderSuccessfully() throws Exception {
            testOrderDto.setStatus(AppConstants.ORDER_STATUS_CANCELLED);
            when(orderService.cancelOrder(42L)).thenReturn(testOrderDto);

            mockMvc.perform(post("/v2/orders/42/cancel"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CANCELLED"));

            verify(orderService).cancelOrder(42L);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(post("/v2/orders/42/cancel"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
