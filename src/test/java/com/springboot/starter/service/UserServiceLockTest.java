package com.springboot.starter.service;

import com.springboot.starter.model.Role;
import com.springboot.starter.model.User;
import com.springboot.starter.repository.UserRepository;
import com.springboot.starter.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class UserServiceLockTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    public void setup() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    public void registerFailedAttempts_and_lock() {
        User u = new User("u","p", Role.USER);
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(u));
        // simulate failures
        for (int i = 0; i < 5; i++) {
            userService.registerFailedAttempt("u");
        }
        // after 5 attempts, user should be locked
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(u));
        boolean locked = userService.isLocked("u");
        assertThat(locked).isTrue();
    }

    @Test
    public void resetFailedAttempts() {
        User u = new User("u","p", Role.USER);
        u.setFailedAttempts(3);
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(u));
        userService.resetFailedAttempts("u");
        verify(userRepository, atLeastOnce()).save(u);
        assertThat(u.getFailedAttempts()).isEqualTo(0);
        assertThat(u.getLockedUntil()).isNull();
    }
}
