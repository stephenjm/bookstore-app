package com.springboot.starter.controller;

import com.springboot.starter.dto.LoginRequest;
import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import com.springboot.starter.service.UserService;
import com.springboot.starter.security.LoginRateLimiterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AuthControllerTest {

    private UserService userService;
    private AuthenticationManager authenticationManager;
    private LoginRateLimiterService loginRateLimiter;
    private AuthController authController;

    @BeforeEach
    public void setup() {
        userService = mock(UserService.class);
        authenticationManager = mock(AuthenticationManager.class);
        loginRateLimiter = mock(LoginRateLimiterService.class);
        when(loginRateLimiter.tryConsumeForIp(anyString())).thenReturn(true);
        when(loginRateLimiter.registerFailureForUser(anyString())).thenReturn(true);
        authController = new AuthController(userService, authenticationManager, loginRateLimiter);
    }

    @Test
    public void register_success_returns201() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("u1");
        req.setPassword("strongpass");

        when(userService.register(any())).thenReturn(new UserDto(1L, "u1", null, null));

        var resp = authController.register(req);
        assertThat(resp.getStatusCode().value()).isEqualTo(201);
    }

    @Test
    public void login_success_returns200() {
        LoginRequest req = new LoginRequest();
        req.setUsername("u1");
        req.setPassword("p1");
        MockHttpServletRequest servletReq = new MockHttpServletRequest();
        servletReq.setRemoteAddr("127.0.0.1");
        when(userService.isLocked("u1")).thenReturn(false);

        var resp = authController.login(req, servletReq);
        assertThat(resp.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    public void login_badCredentials_returns401() {
        LoginRequest req = new LoginRequest();
        req.setUsername("u1");
        req.setPassword("wrong");

        doThrow(new BadCredentialsException("bad")).when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        MockHttpServletRequest servletReq = new MockHttpServletRequest();
        servletReq.setRemoteAddr("127.0.0.1");
        when(userService.isLocked("u1")).thenReturn(false);

        var resp = authController.login(req, servletReq);
        assertThat(resp.getStatusCode().value()).isEqualTo(401);
    }
}
