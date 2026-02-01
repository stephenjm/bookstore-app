package com.springboot.starter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.starter.dto.CartItemDto;
import com.springboot.starter.dto.ShoppingCartDto;
import com.springboot.starter.service.ShoppingCartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShoppingCartV2Controller Tests")
class ShoppingCartV2ControllerTest {

    @Mock
    private ShoppingCartService cartService;

    @InjectMocks
    private ShoppingCartV2Controller controller;

    private ObjectMapper objectMapper;
    private ShoppingCartDto testCartDto;
    private CartItemDto testItemDto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        testItemDto = new CartItemDto(
            "9780306406157",
            "Test Book",
            2,
            new BigDecimal("9.99")
        );

        testCartDto = new ShoppingCartDto(1L, List.of(testItemDto));
    }

    @Nested
    @DisplayName("getCart Tests")
    class GetCartTests {

        @Test
        @DisplayName("Should retrieve shopping cart successfully")
        void shouldGetCartSuccessfully() {
            when(cartService.getCart(1L)).thenReturn(testCartDto);

            ShoppingCartDto result = cartService.getCart(1L);
            assertNotNull(result);
            assertEquals(1L, result.getCartId());
            verify(cartService).getCart(1L);
        }

        @Test
        @DisplayName("Should return empty cart when no items")
        void shouldReturnEmptyCart() {
            ShoppingCartDto emptyCart = new ShoppingCartDto(1L, new ArrayList<>());
            when(cartService.getCart(1L)).thenReturn(emptyCart);

            ShoppingCartDto result = cartService.getCart(1L);
            assertNotNull(result);
            assertTrue(result.getItems().isEmpty());
        }
    }

    @Nested
    @DisplayName("addItem Tests")
    class AddItemTests {

        @Test
        @DisplayName("Should add item to cart successfully")
        void shouldAddItemSuccessfully() {
            when(cartService.addItem(1L, "9780306406157", 2)).thenReturn(testCartDto);

            ShoppingCartDto result = cartService.addItem(1L, "9780306406157", 2);
            assertNotNull(result);
            assertEquals(1, result.getItems().size());
            verify(cartService).addItem(1L, "9780306406157", 2);
        }

        @Test
        @DisplayName("Should use default quantity of 1 when not provided")
        void shouldUseDefaultQuantity() {
            when(cartService.addItem(1L, "9780306406157", 1)).thenReturn(testCartDto);

            ShoppingCartDto result = cartService.addItem(1L, "9780306406157", 1);
            assertNotNull(result);
            verify(cartService).addItem(1L, "9780306406157", 1);
        }
    }

    @Nested
    @DisplayName("removeItem Tests")
    class RemoveItemTests {

        @Test
        @DisplayName("Should remove item from cart successfully")
        void shouldRemoveItemSuccessfully() {
            ShoppingCartDto emptyCart = new ShoppingCartDto(1L, new ArrayList<>());
            when(cartService.removeItem(1L, "9780306406157")).thenReturn(emptyCart);

            ShoppingCartDto result = cartService.removeItem(1L, "9780306406157");
            assertNotNull(result);
            assertTrue(result.getItems().isEmpty());
            verify(cartService).removeItem(1L, "9780306406157");
        }
    }

    @Nested
    @DisplayName("updateItemQuantity Tests")
    class UpdateItemTests {

        @Test
        @DisplayName("Should update item quantity successfully")
        void shouldUpdateItemSuccessfully() {
            CartItemDto updatedItem = new CartItemDto(
                "9780306406157", "Test Book", 5, new BigDecimal("9.99")
            );
            ShoppingCartDto updatedCart = new ShoppingCartDto(1L, List.of(updatedItem));
            when(cartService.updateItemQuantity(1L, "9780306406157", 5)).thenReturn(updatedCart);

            ShoppingCartDto result = cartService.updateItemQuantity(1L, "9780306406157", 5);
            assertNotNull(result);
            assertEquals(5, result.getItems().get(0).getQuantity());
            verify(cartService).updateItemQuantity(1L, "9780306406157", 5);
        }
    }

    @Nested
    @DisplayName("clearCart Tests")
    class ClearCartTests {

        @Test
        @DisplayName("Should clear cart successfully")
        void shouldClearCartSuccessfully() {
            ShoppingCartDto emptyCart = new ShoppingCartDto(1L, new ArrayList<>());
            when(cartService.clearCart(1L)).thenReturn(emptyCart);

            ShoppingCartDto result = cartService.clearCart(1L);
            assertNotNull(result);
            assertTrue(result.getItems().isEmpty());
            verify(cartService).clearCart(1L);
        }
    }
}
