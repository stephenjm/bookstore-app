package com.springboot.starter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.starter.dto.CartItemDto;
import com.springboot.starter.dto.ShoppingCartDto;
import com.springboot.starter.service.ShoppingCartService;
import com.springboot.starter.util.AuthenticationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShoppingCartV2Controller.class)
@DisplayName("ShoppingCartV2Controller Tests")
class ShoppingCartV2ControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShoppingCartService cartService;

    @MockBean
    private AuthenticationHelper authenticationHelper;

    private ShoppingCartDto testCartDto;
    private CartItemDto testItemDto;

    @BeforeEach
    void setUp() {
        testItemDto = new CartItemDto(
            "9780306406157",
            "Test Book",
            2,
            new BigDecimal("9.99")
        );

        testCartDto = new ShoppingCartDto(1L, List.of(testItemDto));
    }

    @Nested
    @DisplayName("GET /v2/shopping-cart Tests")
    class GetCartTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should retrieve shopping cart successfully")
        void shouldGetCartSuccessfully() throws Exception {
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.getCart(1L)).thenReturn(testCartDto);

            mockMvc.perform(get("/v2/shopping-cart"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cartId").value(1))
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.items[0].bookIsbn").value("9780306406157"));

            verify(cartService).getCart(1L);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(get("/v2/shopping-cart"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /v2/shopping-cart/items Tests")
    class AddItemTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should add item to cart successfully")
        void shouldAddItemSuccessfully() throws Exception {
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.addItem(1L, "9780306406157", 2)).thenReturn(testCartDto);

            mockMvc.perform(post("/v2/shopping-cart/items")
                    .param("bookIsbn", "9780306406157")
                    .param("quantity", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[0].quantity").value(2));

            verify(cartService).addItem(1L, "9780306406157", 2);
        }

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should use default quantity of 1 when not provided")
        void shouldUseDefaultQuantity() throws Exception {
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.addItem(1L, "9780306406157", 1)).thenReturn(testCartDto);

            mockMvc.perform(post("/v2/shopping-cart/items")
                    .param("bookIsbn", "9780306406157"))
                    .andExpect(status().isOk());

            verify(cartService).addItem(1L, "9780306406157", 1);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(post("/v2/shopping-cart/items")
                    .param("bookIsbn", "9780306406157")
                    .param("quantity", "1"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("DELETE /v2/shopping-cart/items/{bookIsbn} Tests")
    class RemoveItemTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should remove item from cart successfully")
        void shouldRemoveItemSuccessfully() throws Exception {
            ShoppingCartDto emptyCart = new ShoppingCartDto(1L, new ArrayList<>());
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.removeItem(1L, "9780306406157")).thenReturn(emptyCart);

            mockMvc.perform(delete("/v2/shopping-cart/items/9780306406157"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isEmpty());

            verify(cartService).removeItem(1L, "9780306406157");
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(delete("/v2/shopping-cart/items/9780306406157"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("PUT /v2/shopping-cart/items/{bookIsbn} Tests")
    class UpdateItemTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should update item quantity successfully")
        void shouldUpdateItemSuccessfully() throws Exception {
            CartItemDto updatedItem = new CartItemDto(
                "9780306406157", "Test Book", 5, new BigDecimal("9.99")
            );
            ShoppingCartDto updatedCart = new ShoppingCartDto(1L, List.of(updatedItem));
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.updateItemQuantity(1L, "9780306406157", 5)).thenReturn(updatedCart);

            mockMvc.perform(put("/v2/shopping-cart/items/9780306406157")
                    .param("quantity", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items[0].quantity").value(5));

            verify(cartService).updateItemQuantity(1L, "9780306406157", 5);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(put("/v2/shopping-cart/items/9780306406157")
                    .param("quantity", "5"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("DELETE /v2/shopping-cart Tests")
    class ClearCartTests {

        @Test
        @WithMockUser(username = "user", roles = "USER")
        @DisplayName("Should clear cart successfully")
        void shouldClearCartSuccessfully() throws Exception {
            ShoppingCartDto emptyCart = new ShoppingCartDto(1L, new ArrayList<>());
            when(authenticationHelper.getUserIdFromAuthentication(any())).thenReturn(1L);
            when(cartService.clearCart(1L)).thenReturn(emptyCart);

            mockMvc.perform(delete("/v2/shopping-cart"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.items").isEmpty());

            verify(cartService).clearCart(1L);
        }

        @Test
        @DisplayName("Should require authentication")
        void shouldRequireAuthentication() throws Exception {
            mockMvc.perform(delete("/v2/shopping-cart"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
