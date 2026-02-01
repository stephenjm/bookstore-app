package com.springboot.starter.audit;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Access logger for capturing authentication and login events.
 * Logs: Who, When, Login Status, IP Address
 * Output: access.log file
 */
@Component
public class AccessLogger {

    private static final Logger accessLog = LoggerFactory.getLogger("ACCESS");
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;

    /**
     * Log successful login
     */
    public void logLoginSuccess(String username, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=LOGIN_SUCCESS | IP=%s",
            timestamp, username, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.info(logMessage);
    }

    /**
     * Log failed login attempt
     */
    public void logLoginFailure(String username, String reason, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=LOGIN_FAILURE | REASON=%s | IP=%s",
            timestamp, username, reason, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.warn(logMessage);
    }

    /**
     * Log logout
     */
    public void logLogout(String username, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=LOGOUT | IP=%s",
            timestamp, username, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.info(logMessage);
    }

    /**
     * Log unauthorized access attempt
     */
    public void logUnauthorizedAccess(String username, String endpoint, String reason, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=UNAUTHORIZED_ACCESS | ENDPOINT=%s | REASON=%s | IP=%s",
            timestamp, username, endpoint, reason, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.warn(logMessage);
    }

    /**
     * Log invalid credentials attempt (no user found)
     */
    public void logInvalidCredentials(String username, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=INVALID_CREDENTIALS | IP=%s",
            timestamp, username, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.warn(logMessage);
    }

    /**
     * Log rate limit exceeded
     */
    public void logRateLimitExceeded(String username, String endpoint, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=RATE_LIMIT_EXCEEDED | ENDPOINT=%s | IP=%s",
            timestamp, username, endpoint, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.warn(logMessage);
    }

    /**
     * Log session timeout
     */
    public void logSessionTimeout(String username) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=SESSION_TIMEOUT",
            timestamp, username
        );
        accessLog.info(logMessage);
    }

    /**
     * Log permission denied
     */
    public void logPermissionDenied(String username, String endpoint, String requiredRole, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | EVENT=PERMISSION_DENIED | ENDPOINT=%s | REQUIRED_ROLE=%s | IP=%s",
            timestamp, username, endpoint, requiredRole, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.warn(logMessage);
    }

    /**
     * Log API access (successful operations)
     */
    public void logApiAccess(String username, String method, String endpoint, int statusCode, String ipAddress) {
        String timestamp = formatter.format(Instant.now());
        String logMessage = String.format(
            "[%s] USERNAME=%s | METHOD=%s | ENDPOINT=%s | STATUS=%d | IP=%s",
            timestamp, username, method, endpoint, statusCode, ipAddress != null ? ipAddress : "UNKNOWN"
        );
        accessLog.info(logMessage);
    }
}
