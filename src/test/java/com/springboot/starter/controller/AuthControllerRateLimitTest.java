package com.springboot.starter.controller;

import com.springboot.starter.dto.LoginRequest;
import com.springboot.starter.security.LoginRateLimiterService;
import com.springboot.starter.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class AuthControllerRateLimitTest {

    private UserService userService;
    private AuthenticationManager authenticationManager;
    private LoginRateLimiterService limiter;
    private AuthController authController;

    @BeforeEach
    public void setup() {
        userService = mock(UserService.class);
        authenticationManager = mock(AuthenticationManager.class);
        limiter = new LoginRateLimiterService();
        authController = new AuthController(userService, authenticationManager, limiter);
    }

    @Test
    public void ipRateLimit_triggers429() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("9.9.9.9");
        LoginRequest lr = new LoginRequest();
        lr.setUsername("u"); lr.setPassword("p");

        // consume up to limit
        for (int i = 0; i < 100; i++) {
            authController.login(lr, req);
        }
        var resp = authController.login(lr, req);
        assertThat(resp.getStatusCode().value()).isEqualTo(429);
    }

    @Test
    public void userFailureLock_triggers429() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRemoteAddr("1.2.3.4");
        LoginRequest lr = new LoginRequest();
        lr.setUsername("locked"); lr.setPassword("wrong");

        // make authentication manager throw for wrong creds
        doThrow(new BadCredentialsException("bad")).when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));

        // simulate failed attempts up to limit
        for (int i = 0; i < 5; i++) {
            var r = authController.login(lr, req);
            assertThat(r.getStatusCode().value()).isEqualTo(401);
        }
        var r2 = authController.login(lr, req);
        assertThat(r2.getStatusCode().value()).isEqualTo(429);
    }
}
