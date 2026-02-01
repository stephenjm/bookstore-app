package com.springboot.starter.service;

import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;

public interface UserService {
    UserDto register(RegisterRequest req);
    UserDto createAdmin(RegisterRequest req);
    void updateLastAccess(String username, Instant when);
    UserDetails loadUserByUsername(String username);

    // account lockout helpers
    boolean isLocked(String username);
    void registerFailedAttempt(String username);
    void resetFailedAttempts(String username);
}
