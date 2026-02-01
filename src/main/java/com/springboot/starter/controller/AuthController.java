package com.springboot.starter.controller;

import com.springboot.starter.dto.LoginRequest;
import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import com.springboot.starter.service.UserService;
import com.springboot.starter.security.LoginRateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.Instant;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final LoginRateLimiterService loginRateLimiter;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, LoginRateLimiterService loginRateLimiter) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.loginRateLimiter = loginRateLimiter;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest req) {
        UserDto created = userService.register(req);
        return ResponseEntity.status(201).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest req, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        if (!loginRateLimiter.tryConsumeForIp(ip)) {
            return ResponseEntity.status(429).build();
        }
        // check account lockout via userService
        if (userService.isLocked(req.getUsername())) {
            return ResponseEntity.status(423).build(); // 423 Locked
        }
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
            userService.updateLastAccess(req.getUsername(), Instant.now());
            // on success reset any user failure counter
            loginRateLimiter.resetUser(req.getUsername());
            userService.resetFailedAttempts(req.getUsername());
            return ResponseEntity.ok().build();
        } catch (AuthenticationException ex) {
            // register failure for username and possibly return 429 if user exceeded failures
            boolean allowed = loginRateLimiter.registerFailureForUser(req.getUsername());
            userService.registerFailedAttempt(req.getUsername());
            if (!allowed) return ResponseEntity.status(429).build();
            return ResponseEntity.status(401).build();
        }
    }
}
