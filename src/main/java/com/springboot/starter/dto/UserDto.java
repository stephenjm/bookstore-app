package com.springboot.starter.dto;

import com.springboot.starter.model.Role;

import java.time.Instant;

public class UserDto {
    private Long id;
    private String username;
    private Role role;
    private Instant lastAccess;

    public UserDto() {}

    public UserDto(Long id, String username, Role role, Instant lastAccess) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.lastAccess = lastAccess;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Instant getLastAccess() {
        return lastAccess;
    }

    public void setLastAccess(Instant lastAccess) {
        this.lastAccess = lastAccess;
    }
}
