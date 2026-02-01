package com.springboot.starter.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
