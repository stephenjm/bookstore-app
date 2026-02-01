package com.springboot.starter.config;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor that routes database operations based on transaction readOnly flag.
 * - Read-only transactions (queries) → REPLICA
 * - Read-write transactions (writes) → PRIMARY
 */
@Component
public class DatabaseRoutingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Default to PRIMARY (write); Spring's @Transactional(readOnly=true) will override
        DatabaseContextHolder.setRouteType(DatabaseContextHolder.PRIMARY);

        // Clean up after transaction completes
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCompletion(int status) {
                DatabaseContextHolder.clear();
            }
        });

        return true;
    }
}
