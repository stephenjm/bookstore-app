package com.springboot.starter.service.impl;

import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.Order;
import com.springboot.starter.model.OrderItem;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.OrderRepository;
import com.springboot.starter.service.InventoryService;
import com.springboot.starter.util.AppConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Tests")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Book testBook;
    private Order testOrder;
    private String testIsbn = "9780306406157";
    private Long testUserId = 1L;
    private Long testOrderId = 42L;

    @BeforeEach
    void setUp() {
        testBook = new Book();
        testBook.setIsbn(testIsbn);
        testBook.setTitle("Test Book");
        testBook.setPrice(new BigDecimal("19.99"));

        testOrder = new Order(testUserId, BigDecimal.ZERO);
        testOrder.setId(testOrderId);
        testOrder.setStatus(AppConstants.ORDER_STATUS_PENDING);
        testOrder.setOrderDate(Instant.now());
        testOrder.setItems(new ArrayList<>());
    }

    @Nested
    @DisplayName("createOrder Tests")
    class CreateOrderTests {

        @Test
        @DisplayName("Should create order successfully with single item")
        void shouldCreateOrderSuccessfully() {
            CreateOrderRequest request = new CreateOrderRequest();
            CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
            item.setBookIsbn(testIsbn);
            item.setQuantity(2);
            request.setItems(List.of(item));

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

            OrderDto result = orderService.createOrder(testUserId, request);

            assertNotNull(result);
            assertEquals(testOrderId, result.getId());
            verify(inventoryService).decrementInventory(testIsbn, 2);
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Should throw exception when items list is empty")
        void shouldThrowExceptionWhenEmptyItems() {
            CreateOrderRequest request = new CreateOrderRequest();
            request.setItems(new ArrayList<>());

            assertThrows(BadRequestException.class,
                () -> orderService.createOrder(testUserId, request));
            verifyNoInteractions(inventoryService);
        }

        @Test
        @DisplayName("Should throw exception when items list is null")
        void shouldThrowExceptionWhenNullItems() {
            CreateOrderRequest request = new CreateOrderRequest();
            request.setItems(null);

            assertThrows(BadRequestException.class,
                () -> orderService.createOrder(testUserId, request));
        }

        @Test
        @DisplayName("Should throw exception for invalid quantity (zero)")
        void shouldThrowExceptionForZeroQuantity() {
            CreateOrderRequest request = new CreateOrderRequest();
            CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
            item.setBookIsbn(testIsbn);
            item.setQuantity(0);
            request.setItems(List.of(item));

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));

            assertThrows(BadRequestException.class,
                () -> orderService.createOrder(testUserId, request));
            verifyNoInteractions(inventoryService);
        }

        @Test
        @DisplayName("Should throw exception for invalid quantity (exceeds max)")
        void shouldThrowExceptionForExcessiveQuantity() {
            CreateOrderRequest request = new CreateOrderRequest();
            CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
            item.setBookIsbn(testIsbn);
            item.setQuantity(1001);
            request.setItems(List.of(item));

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));

            assertThrows(BadRequestException.class,
                () -> orderService.createOrder(testUserId, request));
        }

        @Test
        @DisplayName("Should throw exception when book not found")
        void shouldThrowExceptionWhenBookNotFound() {
            CreateOrderRequest request = new CreateOrderRequest();
            CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
            item.setBookIsbn(testIsbn);
            item.setQuantity(1);
            request.setItems(List.of(item));

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> orderService.createOrder(testUserId, request));
        }

        @Test
        @DisplayName("Should create order with multiple items")
        void shouldCreateOrderWithMultipleItems() {
            CreateOrderRequest request = new CreateOrderRequest();
            CreateOrderRequest.OrderLineItem item1 = new CreateOrderRequest.OrderLineItem();
            item1.setBookIsbn(testIsbn);
            item1.setQuantity(1);

            CreateOrderRequest.OrderLineItem item2 = new CreateOrderRequest.OrderLineItem();
            item2.setBookIsbn("9783161484100");
            item2.setQuantity(2);

            request.setItems(List.of(item1, item2));

            Book book2 = new Book();
            book2.setIsbn("9783161484100");
            book2.setPrice(new BigDecimal("15.99"));

            when(bookRepository.findById(testIsbn)).thenReturn(Optional.of(testBook));
            when(bookRepository.findById("9783161484100")).thenReturn(Optional.of(book2));
            when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

            OrderDto result = orderService.createOrder(testUserId, request);

            assertNotNull(result);
            verify(inventoryService).decrementInventory(testIsbn, 1);
            verify(inventoryService).decrementInventory("9783161484100", 2);
        }
    }

    @Nested
    @DisplayName("getOrder Tests")
    class GetOrderTests {

        @Test
        @DisplayName("Should retrieve order successfully")
        void shouldGetOrderSuccessfully() {
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

            OrderDto result = orderService.getOrder(testOrderId);

            assertNotNull(result);
            assertEquals(testOrderId, result.getId());
            verify(orderRepository).findById(testOrderId);
        }

        @Test
        @DisplayName("Should throw exception when order not found")
        void shouldThrowExceptionWhenOrderNotFound() {
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> orderService.getOrder(testOrderId));
        }
    }

    @Nested
    @DisplayName("getUserOrders Tests")
    class GetUserOrdersTests {

        @Test
        @DisplayName("Should return paginated user orders")
        void shouldReturnUserOrders() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Order> page = new PageImpl<>(List.of(testOrder));

            when(orderRepository.findByUserId(testUserId, pageable)).thenReturn(page);

            Page<OrderDto> result = orderService.getUserOrders(testUserId, pageable);

            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            verify(orderRepository).findByUserId(testUserId, pageable);
        }

        @Test
        @DisplayName("Should return empty page when no orders")
        void shouldReturnEmptyPageWhenNoOrders() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Order> page = new PageImpl<>(new ArrayList<>());

            when(orderRepository.findByUserId(testUserId, pageable)).thenReturn(page);

            Page<OrderDto> result = orderService.getUserOrders(testUserId, pageable);

            assertNotNull(result);
            assertEquals(0, result.getContent().size());
        }
    }

    @Nested
    @DisplayName("completeOrder Tests")
    class CompleteOrderTests {

        @Test
        @DisplayName("Should complete pending order successfully")
        void shouldCompleteOrderSuccessfully() {
            testOrder.setStatus(AppConstants.ORDER_STATUS_PENDING);
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

            OrderDto result = orderService.completeOrder(testOrderId);

            assertNotNull(result);
            assertEquals(AppConstants.ORDER_STATUS_COMPLETED, testOrder.getStatus());
            verify(orderRepository).save(testOrder);
        }

        @Test
        @DisplayName("Should throw exception when completing non-pending order")
        void shouldThrowExceptionWhenCompletingNonPendingOrder() {
            testOrder.setStatus(AppConstants.ORDER_STATUS_COMPLETED);
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

            assertThrows(BadRequestException.class,
                () -> orderService.completeOrder(testOrderId));
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when order not found")
        void shouldThrowExceptionWhenOrderNotFound() {
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> orderService.completeOrder(testOrderId));
        }
    }

    @Nested
    @DisplayName("cancelOrder Tests")
    class CancelOrderTests {

        @Test
        @DisplayName("Should cancel pending order and restore inventory")
        void shouldCancelPendingOrderSuccessfully() {
            testOrder.setStatus(AppConstants.ORDER_STATUS_PENDING);
            OrderItem item = new OrderItem(testIsbn, 2, new BigDecimal("19.99"));
            testOrder.getItems().add(item);

            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

            OrderDto result = orderService.cancelOrder(testOrderId);

            assertNotNull(result);
            assertEquals(AppConstants.ORDER_STATUS_CANCELLED, testOrder.getStatus());
            verify(inventoryService).incrementInventory(testIsbn, 2);
            verify(orderRepository).save(testOrder);
        }

        @Test
        @DisplayName("Should throw exception when cancelling completed order")
        void shouldThrowExceptionWhenCancellingCompletedOrder() {
            testOrder.setStatus(AppConstants.ORDER_STATUS_COMPLETED);
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

            assertThrows(BadRequestException.class,
                () -> orderService.cancelOrder(testOrderId));
            verifyNoInteractions(inventoryService);
        }

        @Test
        @DisplayName("Should not restore inventory if already cancelled")
        void shouldNotRestoreInventoryIfAlreadyCancelled() {
            testOrder.setStatus(AppConstants.ORDER_STATUS_CANCELLED);
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

            OrderDto result = orderService.cancelOrder(testOrderId);

            assertNotNull(result);
            verifyNoInteractions(inventoryService);
        }

        @Test
        @DisplayName("Should throw exception when order not found")
        void shouldThrowExceptionWhenOrderNotFound() {
            when(orderRepository.findById(testOrderId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> orderService.cancelOrder(testOrderId));
        }
    }
}
