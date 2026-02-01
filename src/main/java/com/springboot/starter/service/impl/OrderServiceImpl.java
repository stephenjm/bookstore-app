package com.springboot.starter.service.impl;

import com.springboot.starter.audit.AuditLogger;
import com.springboot.starter.dto.CreateOrderRequest;
import com.springboot.starter.dto.OrderDto;
import com.springboot.starter.dto.OrderItemDto;
import com.springboot.starter.exception.BadRequestException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Book;
import com.springboot.starter.model.Order;
import com.springboot.starter.model.OrderItem;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.repository.OrderRepository;
import com.springboot.starter.service.InventoryService;
import com.springboot.starter.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Map;
import java.util.function.Function;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final InventoryService inventoryService;
    private final AuditLogger auditLogger;

    public OrderServiceImpl(OrderRepository orderRepository, BookRepository bookRepository,
                          InventoryService inventoryService, AuditLogger auditLogger) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.inventoryService = inventoryService;
        this.auditLogger = auditLogger;
    }

    @Override
    public OrderDto createOrder(Long userId, CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }

        Order order = new Order(userId, BigDecimal.ZERO);
        BigDecimal totalPrice = BigDecimal.ZERO;

        // Validate and add items
        for (CreateOrderRequest.OrderLineItem item : request.getItems()) {
            Book book = bookRepository.findById(item.getBookIsbn())
                .orElseThrow(() -> new NotFoundException("Book not found: " + item.getBookIsbn()));

            if (item.getQuantity() <= 0) {
                throw new BadRequestException("Quantity must be greater than 0");
            }

            // Check inventory and decrement
            inventoryService.decrementInventory(item.getBookIsbn(), item.getQuantity());

            BigDecimal itemPrice = book.getPrice() != null ? book.getPrice() : BigDecimal.ZERO;
            BigDecimal itemTotal = itemPrice.multiply(new BigDecimal(item.getQuantity()));
            totalPrice = totalPrice.add(itemTotal);

            OrderItem orderItem = new OrderItem(item.getBookIsbn(), item.getQuantity(), itemPrice);
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        order.setTotalPrice(totalPrice);
        order.setNotes(request.getNotes());
        order.setStatus("PENDING");
        order.setOrderDate(Instant.now());

        return convertToDto(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));
        return convertToDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDto> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable)
            .map(this::convertToDto);
    }

    @Override
    public OrderDto completeOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!"PENDING".equals(order.getStatus())) {
            throw new BadRequestException("Only pending orders can be completed");
        }

        order.setStatus("COMPLETED");
        order.setUpdatedAt(Instant.now());
        return convertToDto(orderRepository.save(order));
    }

    @Override
    public OrderDto cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Order not found"));

        if ("COMPLETED".equals(order.getStatus())) {
            throw new BadRequestException("Cannot cancel completed orders");
        }

        // Restore inventory if order was pending
        if ("PENDING".equals(order.getStatus())) {
            for (OrderItem item : order.getItems()) {
                inventoryService.incrementInventory(item.getBookIsbn(), item.getQuantity());
            }
        }

        order.setStatus("CANCELLED");
        order.setUpdatedAt(Instant.now());
        return convertToDto(orderRepository.save(order));
    }

    private OrderDto convertToDto(Order order) {
        // Batch fetch: collect all ISBNs and fetch books in ONE query
        Set<String> isbnList = order.getItems().stream()
            .map(OrderItem::getBookIsbn)
            .collect(Collectors.toSet());

        Map<String, Book> bookMap = bookRepository.findAllById(isbnList)
            .stream()
            .collect(Collectors.toMap(Book::getIsbn, Function.identity()));

        var itemDtos = order.getItems().stream()
            .map(item -> {
                Book book = bookMap.getOrDefault(item.getBookIsbn(), new Book());
                return new OrderItemDto(
                    item.getBookIsbn(),
                    book.getTitle() != null ? book.getTitle() : "Unknown",
                    item.getQuantity(),
                    item.getPriceAtPurchase()
                );
            })
            .collect(Collectors.toList());

        return new OrderDto(
            order.getId(),
            order.getUserId(),
            order.getOrderDate(),
            order.getStatus(),
            order.getTotalPrice(),
            itemDtos
        );
    }
}
