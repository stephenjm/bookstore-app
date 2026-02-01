package com.springboot.starter.service;

import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import com.springboot.starter.exception.ConflictException;
import com.springboot.starter.model.Role;
import com.springboot.starter.model.User;
import com.springboot.starter.repository.UserRepository;
import com.springboot.starter.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    public void setup() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserServiceImpl(userRepository, passwordEncoder);
        // make save return the passed user so service receives persisted entity
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    public void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("newuser");
        req.setPassword("strongpassword");

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("strongpassword")).thenReturn("encodedpwd");

        UserDto dto = userService.register(req);

        ArgumentCaptor<com.springboot.starter.model.User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("newuser");
        assertThat(saved.getPassword()).isEqualTo("encodedpwd");
        assertThat(saved.getRole()).isEqualTo(Role.USER);
        assertThat(dto.getUsername()).isEqualTo("newuser");
    }

    @Test
    public void register_duplicateUsername_throwsConflict() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("exists");
        req.setPassword("strongpassword");

        when(userRepository.findByUsername("exists")).thenReturn(Optional.of(new User()));

        assertThrows(ConflictException.class, () -> userService.register(req));
    }
}
