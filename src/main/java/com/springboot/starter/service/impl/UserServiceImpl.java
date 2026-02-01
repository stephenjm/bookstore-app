package com.springboot.starter.service.impl;

import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import com.springboot.starter.exception.ConflictException;
import com.springboot.starter.exception.NotFoundException;
import com.springboot.starter.model.Role;
import com.springboot.starter.model.User;
import com.springboot.starter.repository.UserRepository;
import com.springboot.starter.service.UserService;
import com.springboot.starter.util.PasswordPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // lockout policy
    private final int maxFailedAttempts = 5;
    private final Duration lockDuration = Duration.ofMinutes(15);

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDto register(RegisterRequest req) {
        Optional<User> maybe = userRepository.findByUsername(req.getUsername());
        if (maybe.isPresent()) throw new ConflictException("username already exists");
        PasswordPolicy.validate(req.getPassword());
        User u = new User(req.getUsername(), passwordEncoder.encode(req.getPassword()), Role.USER);
        u = userRepository.save(u);
        return new UserDto(u.getId(), u.getUsername(), u.getRole(), u.getLastAccess());
    }

    @Override
    public UserDto createAdmin(RegisterRequest req) {
        Optional<User> maybe = userRepository.findByUsername(req.getUsername());
        if (maybe.isPresent()) throw new ConflictException("username already exists");
        PasswordPolicy.validate(req.getPassword());
        User u = new User(req.getUsername(), passwordEncoder.encode(req.getPassword()), Role.ADMIN);
        u = userRepository.save(u);
        return new UserDto(u.getId(), u.getUsername(), u.getRole(), u.getLastAccess());
    }

    @Override
    public void updateLastAccess(String username, Instant when) {
        User u = userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("user not found"));
        u.setLastAccess(when);
        userRepository.save(u);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User u = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("user not found"));
        return new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(), List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
    }

    @Override
    public boolean isLocked(String username) {
        Optional<User> maybe = userRepository.findByUsername(username);
        if (maybe.isEmpty()) return false;
        User u = maybe.get();
        Instant until = u.getLockedUntil();
        if (until == null) return false;
        if (Instant.now().isAfter(until)) {
            // unlock
            u.setLockedUntil(null);
            u.setFailedAttempts(0);
            userRepository.save(u);
            return false;
        }
        return true;
    }

    @Override
    public void registerFailedAttempt(String username) {
        User u = userRepository.findByUsername(username).orElse(null);
        if (u == null) return;
        int fail = u.getFailedAttempts() + 1;
        u.setFailedAttempts(fail);
        if (fail >= maxFailedAttempts) {
            u.setLockedUntil(Instant.now().plus(lockDuration));
        }
        userRepository.save(u);
    }

    @Override
    public void resetFailedAttempts(String username) {
        Optional<User> maybe = userRepository.findByUsername(username);
        if (maybe.isEmpty()) return;
        User u = maybe.get();
        u.setFailedAttempts(0);
        u.setLockedUntil(null);
        userRepository.save(u);
    }
}
