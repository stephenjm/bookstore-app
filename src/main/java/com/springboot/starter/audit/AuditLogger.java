package com.springboot.starter.audit;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Audit logger for capturing detailed operational events.
 * Logs: Who, What, When, Result, Details
 * Output: audit.log file
 */
@Component
public class AuditLogger {

    private static final Logger auditLog = LoggerFactory.getLogger("AUDIT");
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;

    /**
     * Log an operation
     */
    public void logOperation(String username, String action, String resourceType,
                            String resourceId, String result, String details) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USER=%s | ACTION=%s | RESOURCE=%s:%s | RESULT=%s | DETAILS=%s",
            timestamp, username, action, resourceType, resourceId, result, details
        );
        auditLog.info(logMessage);
    }

    /**
     * Log order creation
     */
    public void logOrderCreated(String username, Long orderId, int itemCount, String totalPrice, String status) {
        logOperation(username, "ORDER_CREATED", "ORDER", orderId.toString(), "SUCCESS",
            String.format("items=%d, total=%s, status=%s", itemCount, totalPrice, status));
    }

    /**
     * Log order completion
     */
    public void logOrderCompleted(String username, Long orderId) {
        logOperation(username, "ORDER_COMPLETED", "ORDER", orderId.toString(), "SUCCESS",
            "Order marked as completed");
    }

    /**
     * Log order cancellation
     */
    public void logOrderCancelled(String username, Long orderId, int itemCount) {
        logOperation(username, "ORDER_CANCELLED", "ORDER", orderId.toString(), "SUCCESS",
            String.format("Inventory restored for %d items", itemCount));
    }

    /**
     * Log item added to cart
     */
    public void logCartItemAdded(String username, String bookIsbn, int quantity) {
        logOperation(username, "CART_ITEM_ADDED", "CART_ITEM", bookIsbn, "SUCCESS",
            String.format("quantity=%d", quantity));
    }

    /**
     * Log item removed from cart
     */
    public void logCartItemRemoved(String username, String bookIsbn) {
        logOperation(username, "CART_ITEM_REMOVED", "CART_ITEM", bookIsbn, "SUCCESS",
            "Item removed from cart");
    }

    /**
     * Log cart cleared
     */
    public void logCartCleared(String username, int itemCount) {
        logOperation(username, "CART_CLEARED", "CART", "ALL", "SUCCESS",
            String.format("Cleared %d items", itemCount));
    }

    /**
     * Log inventory operation
     */
    public void logInventoryAdjustment(String operator, String bookIsbn, String operation,
                                       int quantity, int newLevel) {
        logOperation(operator, "INVENTORY_" + operation, "INVENTORY", bookIsbn, "SUCCESS",
            String.format("quantity=%d, new_level=%d", quantity, newLevel));
    }

    /**
     * Log failed operations
     */
    public void logFailure(String username, String action, String resourceType,
                          String resourceId, String errorMessage) {
        logOperation(username, action, resourceType, resourceId, "FAILURE", errorMessage);
    }

    /**
     * Log unauthorized access attempts
     */
    public void logUnauthorizedAccess(String username, String action, String reason) {
        logOperation(username, action, "AUTHORIZATION", "DENIED", "FAILURE", reason);
    }

    /**
     * Log data access
     */
    public void logDataAccess(String username, String action, String resourceType, String resourceId) {
        logOperation(username, action, resourceType, resourceId, "SUCCESS", "Data accessed");
    }
}
