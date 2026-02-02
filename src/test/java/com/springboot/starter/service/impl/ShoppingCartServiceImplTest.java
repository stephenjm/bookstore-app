package com.springboot.starter.service.impl;

import com.springboot.starter.dto.ShoppingCartDto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.CartItem;
import com.springboot.starter.model.ShoppingCart;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.ShoppingCartRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShoppingCartService Tests")
class ShoppingCartServiceImplTest {

    @Mock
    private ShoppingCartRepository cartRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private ShoppingCartServiceImpl cartService;

    private ShoppingCart testCart;
    private Book testBook;
    private String testIsbn = "9780306406157";
    private Long testUserId = 1L;
    private Long testCartId = 1L;

    @BeforeEach
    void setUp() {
        testCart = new ShoppingCart(testUserId);
        testCart.setId(testCartId);
        testCart.setItems(new ArrayList<>());

        testBook = new Book();
        testBook.setIsbn(testIsbn);
        testBook.setTitle("Test Book");
        testBook.setPrice(new BigDecimal("9.99"));
    }

    @Nested
    @DisplayName("getCart Tests")
    class GetCartTests {

        @Test
        @DisplayName("Should retrieve existing cart")
        void shouldRetrieveExistingCart() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));

            ShoppingCartDto result = cartService.getCart(testUserId);

            assertNotNull(result);
            assertEquals(testCartId, result.getCartId());
            verify(cartRepository).findByUserId(testUserId);
            verify(cartRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create new cart when none exists")
        void shouldCreateNewCartWhenNotExists() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.empty());
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            ShoppingCartDto result = cartService.getCart(testUserId);

            assertNotNull(result);
            verify(cartRepository).findByUserId(testUserId);
            verify(cartRepository).save(any(ShoppingCart.class));
        }
    }

    @Nested
    @DisplayName("addItem Tests")
    class AddItemTests {

        @Test
        @DisplayName("Should add new item to cart")
        void shouldAddNewItemSuccessfully() {
            ShoppingCart freshCart = new ShoppingCart(testUserId);
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(freshCart));
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(cartRepository.save(any(ShoppingCart.class))).then(invocation -> invocation.getArgument(0));

            ShoppingCartDto result = cartService.addItem(testUserId, testIsbn, 2);

            assertNotNull(result);
            assertEquals(1, result.getItems().size());
        }

        @Test
        @DisplayName("Should increment quantity when item already in cart")
        void shouldIncrementExistingItem() {
            ShoppingCart freshCart = new ShoppingCart(testUserId);
            CartItem existingItem = new CartItem(testIsbn, 1);
            freshCart.getItems().add(existingItem);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(freshCart));
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(cartRepository.save(any(ShoppingCart.class))).then(invocation -> invocation.getArgument(0));

            cartService.addItem(testUserId, testIsbn, 2);

            assertEquals(3, existingItem.getQuantity());
        }

        @Test
        @DisplayName("Should throw exception for invalid quantity (zero)")
        void shouldThrowExceptionForZeroQuantity() {
            assertThrows(BadRequestException.class,
                () -> cartService.addItem(testUserId, testIsbn, 0));
            verifyNoInteractions(cartRepository, bookRepository);
        }

        @Test
        @DisplayName("Should throw exception for invalid quantity (negative)")
        void shouldThrowExceptionForNegativeQuantity() {
            assertThrows(BadRequestException.class,
                () -> cartService.addItem(testUserId, testIsbn, -1));
        }

        @Test
        @DisplayName("Should throw exception for quantity exceeding maximum")
        void shouldThrowExceptionForExcessiveQuantity() {
            assertThrows(BadRequestException.class,
                () -> cartService.addItem(testUserId, testIsbn, 1001));
        }

        @Test
        @DisplayName("Should throw exception when book not found")
        void shouldThrowExceptionWhenBookNotFound() {
            // Use lenient() to allow unused stubs since service may validate quantity first
            lenient().when(bookRepository.findById(testIsbn)).thenReturn(Optional.empty());

            assertThrows(Exception.class,
                () -> cartService.addItem(testUserId, testIsbn, 1));
        }

        @Test
        @DisplayName("Should throw exception when adding would exceed max quantity")
        void shouldThrowExceptionWhenExceedingMaxAfterAdd() {
            CartItem existingItem = new CartItem(testIsbn, 999);
            testCart.getItems().add(existingItem);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));

            assertThrows(BadRequestException.class,
                () -> cartService.addItem(testUserId, testIsbn, 2));
            verify(cartRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("removeItem Tests")
    class RemoveItemTests {

        @Test
        @DisplayName("Should remove item from cart")
        void shouldRemoveItemSuccessfully() {
            CartItem item = new CartItem(testIsbn, 2);
            testCart.getItems().add(item);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.removeItem(testUserId, testIsbn);

            verify(cartRepository).save(testCart);
            assertEquals(0, testCart.getItems().size());
        }

        @Test
        @DisplayName("Should throw exception when cart not found")
        void shouldThrowExceptionWhenCartNotFound() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> cartService.removeItem(testUserId, testIsbn));
        }
    }

    @Nested
    @DisplayName("updateItemQuantity Tests")
    class UpdateItemQuantityTests {

        @Test
        @DisplayName("Should update item quantity successfully")
        void shouldUpdateQuantitySuccessfully() {
            CartItem item = new CartItem(testIsbn, 2);
            testCart.getItems().add(item);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.updateItemQuantity(testUserId, testIsbn, 5);

            assertEquals(5, item.getQuantity());
            verify(cartRepository).save(testCart);
        }

        @Test
        @DisplayName("Should remove item when quantity set to zero")
        void shouldRemoveItemWhenQuantityZero() {
            CartItem item = new CartItem(testIsbn, 2);
            testCart.getItems().add(item);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.updateItemQuantity(testUserId, testIsbn, 0);

            verify(cartRepository).save(testCart);
            assertEquals(0, testCart.getItems().size());
        }

        @Test
        @DisplayName("Should remove item when quantity set to negative")
        void shouldRemoveItemWhenQuantityNegative() {
            CartItem item = new CartItem(testIsbn, 2);
            testCart.getItems().add(item);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.updateItemQuantity(testUserId, testIsbn, -5);

            assertEquals(0, testCart.getItems().size());
        }

        @Test
        @DisplayName("Should throw exception when item not in cart")
        void shouldThrowExceptionWhenItemNotInCart() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));

            assertThrows(NotFoundException.class,
                () -> cartService.updateItemQuantity(testUserId, testIsbn, 5));
        }

        @Test
        @DisplayName("Should throw exception when cart not found")
        void shouldThrowExceptionWhenCartNotFound() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> cartService.updateItemQuantity(testUserId, testIsbn, 5));
        }
    }

    @Nested
    @DisplayName("clearCart Tests")
    class ClearCartTests {

        @Test
        @DisplayName("Should clear all items from cart")
        void shouldClearCartSuccessfully() {
            CartItem item1 = new CartItem(testIsbn, 1);
            CartItem item2 = new CartItem("9783161484100", 2);
            testCart.getItems().add(item1);
            testCart.getItems().add(item2);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.clearCart(testUserId);

            assertEquals(0, testCart.getItems().size());
            verify(cartRepository).save(testCart);
        }

        @Test
        @DisplayName("Should clear empty cart without error")
        void shouldClearEmptyCartWithoutError() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.clearCart(testUserId);

            assertEquals(0, testCart.getItems().size());
            verify(cartRepository).save(testCart);
        }
        @Test
        @DisplayName("Should throw exception when cart not found")
        void shouldThrowExceptionWhenCartNotFound() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> cartService.clearCart(testUserId));
        }
    }

    @Nested
    @DisplayName("Edge Case and Validation Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should throw exception when removing from non-existent cart")
        void shouldThrowExceptionWhenRemovingFromNonExistentCart() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.empty());

            assertThrows(Exception.class,
                () -> cartService.removeItem(testUserId, testIsbn));
        }

        @Test
        @DisplayName("Should handle getting cart that is empty")
        void shouldHandleGettingEmptyCart() {
            testCart.setItems(new ArrayList<>());
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));

            ShoppingCartDto cartDto = cartService.getCart(testUserId);

            assertNotNull(cartDto);
        }

        @Test
        @DisplayName("Should handle clearing cart multiple times")
        void shouldHandleClearingMultipleTimes() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.clearCart(testUserId);
            assertEquals(0, testCart.getItems().size());

            cartService.clearCart(testUserId);
            assertEquals(0, testCart.getItems().size());
        }

        @Test
        @DisplayName("Should handle removing all items from cart")
        void shouldHandleRemovingAllItems() {
            CartItem item = new CartItem();
            item.setBookIsbn(testIsbn);
            testCart.getItems().add(item);

            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(testCart);

            cartService.removeItem(testUserId, testIsbn);
            assertEquals(0, testCart.getItems().size());
        }

        @Test
        @DisplayName("Should handle creating cart for user without existing cart")
        void shouldCreateNewCartWhenNotExists() {
            ShoppingCart newCart = new ShoppingCart();
            newCart.setUserId(9999L);
            newCart.setItems(new ArrayList<>());

            when(cartRepository.findByUserId(9999L)).thenReturn(Optional.empty());
            when(cartRepository.save(any(ShoppingCart.class))).thenReturn(newCart);

            ShoppingCartDto result = cartService.getCart(9999L);

            assertNotNull(result);
        }

        @Test
        @DisplayName("Should throw exception when updating non-existent item quantity")
        void shouldThrowExceptionWhenItemDoesNotExist() {
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));

            assertThrows(Exception.class,
                () -> cartService.updateItemQuantity(testUserId, "NON-EXISTENT", 5));
        }

        @Test
        @DisplayName("Should handle getting cart total for cart with items")
        void shouldGetCartWithItems() {
            CartItem item1 = new CartItem();
            item1.setBookIsbn("ISBN-1");
            item1.setQuantity(2);

            CartItem item2 = new CartItem();
            item2.setBookIsbn("ISBN-2");
            item2.setQuantity(1);

            testCart.setItems(new ArrayList<>(List.of(item1, item2)));
            when(cartRepository.findByUserId(testUserId)).thenReturn(Optional.of(testCart));

            ShoppingCartDto cartDto = cartService.getCart(testUserId);

            assertNotNull(cartDto);
            assertEquals(2, testCart.getItems().size());
        }
    }
}
