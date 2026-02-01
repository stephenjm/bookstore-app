package com.springboot.starter.config;

/**
 * Thread-local holder for database routing context.
 * Stores whether current transaction is read-only or read-write.
 */
public class DatabaseContextHolder {
    private static final ThreadLocal<String> contextHolder = ThreadLocal.withInitial(() -> "PRIMARY");

    public static final String PRIMARY = "PRIMARY";
    public static final String REPLICA = "REPLICA";

    public static void setRouteType(String routeType) {
        contextHolder.set(routeType);
    }

    public static String getRouteType() {
        return contextHolder.get();
    }

    public static void clear() {
        contextHolder.remove();
    }
}
