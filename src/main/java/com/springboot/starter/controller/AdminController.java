package com.springboot.starter.controller;

import com.springboot.starter.dto.RegisterRequest;
import com.springboot.starter.dto.UserDto;
import com.springboot.starter.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> createAdmin(@Valid @RequestBody RegisterRequest req) {
        UserDto created = userService.createAdmin(req);
        return ResponseEntity.status(201).body(created);
    }
}
