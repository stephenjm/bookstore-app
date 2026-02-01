package com.springboot.starter.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginRateLimiterServiceTest {

    @Test
    public void ipLimitCounts() {
        LoginRateLimiterService s = new LoginRateLimiterService();
        String ip = "1.2.3.4";
        for (int i = 0; i < 100; i++) {
            boolean ok = s.tryConsumeForIp(ip);
            if (i < 100) assertThat(ok).isTrue();
        }
        // next should be false (101st)
        boolean ok = s.tryConsumeForIp(ip);
        assertThat(ok).isFalse();
    }

    @Test
    public void userFailureLimit() {
        LoginRateLimiterService s = new LoginRateLimiterService();
        String user = "bob";
        for (int i = 0; i < 5; i++) {
            boolean ok = s.registerFailureForUser(user);
            assertThat(ok).isTrue();
        }
        boolean ok = s.registerFailureForUser(user);
        assertThat(ok).isFalse();
    }
}
