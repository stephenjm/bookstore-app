package com.springboot.starter.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoginRateLimiterService {

    private static class Window {
        volatile long windowStartMillis;
        final AtomicInteger count = new AtomicInteger(0);
    }

    private final Map<String, Window> ipWindows = new ConcurrentHashMap<>();
    private final Map<String, Window> userWindows = new ConcurrentHashMap<>();

    // configuration - feel free to tune
    private final long windowMillis = 60_000L; // 1 minute
    private final int maxIpAttemptsPerWindow = 100; // per IP per minute
    private final int maxUserFailuresPerWindow = 5; // per username per minute

    public boolean tryConsumeForIp(String ip) {
        Window w = ipWindows.computeIfAbsent(ip, k -> new Window());
        synchronized (w) {
            long now = Instant.now().toEpochMilli();
            if (now - w.windowStartMillis > windowMillis) {
                w.windowStartMillis = now;
                w.count.set(0);
            }
            int cur = w.count.incrementAndGet();
            return cur <= maxIpAttemptsPerWindow;
        }
    }

    public void resetIp(String ip) {
        ipWindows.remove(ip);
    }

    // call this on authentication failure for the username
    public boolean registerFailureForUser(String username) {
        Window w = userWindows.computeIfAbsent(username, k -> new Window());
        synchronized (w) {
            long now = Instant.now().toEpochMilli();
            if (now - w.windowStartMillis > windowMillis) {
                w.windowStartMillis = now;
                w.count.set(0);
            }
            int cur = w.count.incrementAndGet();
            return cur <= maxUserFailuresPerWindow;
        }
    }

    public void resetUser(String username) {
        userWindows.remove(username);
    }

    // helper getters for tests
    public int getIpCount(String ip) {
        Window w = ipWindows.get(ip);
        return w == null ? 0 : w.count.get();
    }

    public int getUserCount(String username) {
        Window w = userWindows.get(username);
        return w == null ? 0 : w.count.get();
    }
}
