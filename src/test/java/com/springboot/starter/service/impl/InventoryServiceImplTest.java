package com.springboot.starter.service.impl;

import com.springboot.starter.dto.BookV2Dto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.Inventory;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.InventoryRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService Tests")
class InventoryServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Book testBook;
    private Inventory testInventory;
    private String testIsbn = "9780306406157";

    @BeforeEach
    void setUp() {
        testBook = new Book();
        testBook.setIsbn(testIsbn);
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setPublisher("Test Publisher");
        testBook.setPrice(new BigDecimal("9.99"));
        testBook.setCategory("Fiction");
        testBook.setDescription("Test Description");

        testInventory = new Inventory(testIsbn, 10);
        testInventory.setId(1L);
    }

    @Nested
    @DisplayName("getBookWithInventory Tests")
    class GetBookWithInventoryTests {

        @Test
        @DisplayName("Should return BookV2Dto with inventory")
        void shouldReturnBookWithInventory() {
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            BookV2Dto result = inventoryService.getBookWithInventory(testIsbn);

            assertNotNull(result);
            assertEquals(testIsbn, result.getIsbn());
            assertEquals("Test Book", result.getTitle());
            assertEquals(10, result.getAvailableQuantity());
            verify(bookRepository).findById(testIsbn);
            verify(inventoryRepository).findByBookIsbn(testIsbn);
        }

        @Test
        @DisplayName("Should throw NotFoundException when book not found")
        void shouldThrowNotFoundExceptionForMissingBook() {
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> inventoryService.getBookWithInventory(testIsbn));
            verify(bookRepository).findById(testIsbn);
            verifyNoInteractions(inventoryRepository);
        }

        @Test
        @DisplayName("Should throw NotFoundException when inventory not found")
        void shouldThrowNotFoundExceptionForMissingInventory() {
            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> inventoryService.getBookWithInventory(testIsbn));
            verify(bookRepository).findById(testIsbn);
            verify(inventoryRepository).findByBookIsbn(testIsbn);
        }

        @Test
        @DisplayName("Should use default values for null fields")
        void shouldUseDefaultsForNullFields() {
            testBook.setCategory(null);
            testBook.setDescription(null);
            testBook.setPrice(null);

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            BookV2Dto result = inventoryService.getBookWithInventory(testIsbn);

            assertEquals(AppConstants.DEFAULT_CATEGORY, result.getCategory());
            assertEquals(AppConstants.DEFAULT_DESCRIPTION, result.getDescription());
            assertEquals(AppConstants.DEFAULT_PRICE, result.getPrice());
        }
    }

    @Nested
    @DisplayName("isInStock Tests")
    class IsInStockTests {

        @Test
        @DisplayName("Should return true when inventory is positive")
        void shouldReturnTrueWhenInStock() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            boolean result = inventoryService.isInStock(testIsbn);

            assertTrue(result);
            verify(inventoryRepository).findByBookIsbn(testIsbn);
        }

        @Test
        @DisplayName("Should return false when inventory is zero")
        void shouldReturnFalseWhenOutOfStock() {
            testInventory.setQuantity(0);
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            boolean result = inventoryService.isInStock(testIsbn);

            assertFalse(result);
        }

        @Test
        @DisplayName("Should return false when book not found")
        void shouldReturnFalseWhenBookNotFound() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.empty());

            boolean result = inventoryService.isInStock(testIsbn);

            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("createInventoryForBook Tests")
    class CreateInventoryTests {

        @Test
        @DisplayName("Should create inventory with valid quantity")
        void shouldCreateInventorySuccessfully() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.empty());

            inventoryService.createInventoryForBook(testIsbn, 10);

            verify(inventoryRepository).findByBookIsbn(testIsbn);
            verify(inventoryRepository).save(any(Inventory.class));
        }

        @Test
        @DisplayName("Should throw BadRequestException when quantity less than 1")
        void shouldThrowExceptionForInvalidQuantity() {
            assertThrows(BadRequestException.class,
                () -> inventoryService.createInventoryForBook(testIsbn, 0));
            verifyNoInteractions(inventoryRepository);
        }

        @Test
        @DisplayName("Should throw BadRequestException when inventory already exists")
        void shouldThrowExceptionWhenInventoryExists() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            assertThrows(BadRequestException.class,
                () -> inventoryService.createInventoryForBook(testIsbn, 10));
            verify(inventoryRepository).findByBookIsbn(testIsbn);
            verify(inventoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("decrementInventory Tests")
    class DecrementInventoryTests {

        @Test
        @DisplayName("Should decrement inventory successfully")
        void shouldDecrementSuccessfully() {
            when(inventoryRepository.findByBookIsbnForUpdate(testIsbn)).thenReturn(Optional.of(testInventory));

            inventoryService.decrementInventory(testIsbn, 3);

            verify(inventoryRepository).findByBookIsbnForUpdate(testIsbn);
            verify(inventoryRepository).save(testInventory);
            assertEquals(7, testInventory.getQuantity());
        }

        @Test
        @DisplayName("Should throw exception when insufficient inventory")
        void shouldThrowExceptionWhenInsufficientInventory() {
            when(inventoryRepository.findByBookIsbnForUpdate(testIsbn)).thenReturn(Optional.of(testInventory));

            assertThrows(BadRequestException.class,
                () -> inventoryService.decrementInventory(testIsbn, 15));
            verify(inventoryRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when inventory not found")
        void shouldThrowExceptionWhenInventoryNotFound() {
            when(inventoryRepository.findByBookIsbnForUpdate(testIsbn)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> inventoryService.decrementInventory(testIsbn, 1));
        }

        @Test
        @DisplayName("Should not allow negative inventory")
        void shouldNotAllowNegativeInventory() {
            testInventory.setQuantity(5);
            when(inventoryRepository.findByBookIsbnForUpdate(testIsbn)).thenReturn(Optional.of(testInventory));

            assertThrows(BadRequestException.class,
                () -> inventoryService.decrementInventory(testIsbn, 10));
            verify(inventoryRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("incrementInventory Tests")
    class IncrementInventoryTests {

        @Test
        @DisplayName("Should increment inventory successfully")
        void shouldIncrementSuccessfully() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.of(testInventory));

            inventoryService.incrementInventory(testIsbn, 5);

            verify(inventoryRepository).findByBookIsbn(testIsbn);
            verify(inventoryRepository).save(testInventory);
            assertEquals(15, testInventory.getQuantity());
        }

        @Test
        @DisplayName("Should throw exception for zero or negative quantity")
        void shouldThrowExceptionForInvalidQuantity() {
            assertThrows(BadRequestException.class,
                () -> inventoryService.incrementInventory(testIsbn, 0));

            assertThrows(BadRequestException.class,
                () -> inventoryService.incrementInventory(testIsbn, -1));

            verifyNoInteractions(inventoryRepository);
        }

        @Test
        @DisplayName("Should throw exception when inventory not found")
        void shouldThrowExceptionWhenInventoryNotFound() {
            when(inventoryRepository.findByBookIsbn(testIsbn)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> inventoryService.incrementInventory(testIsbn, 5));
        }
    }
}
