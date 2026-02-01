package com.springboot.starter.util;

import com.springboot.starter.exception.BadRequestException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public final class PasswordPolicy {

    private static final int MIN_LENGTH = 8;
    private static final Set<String> blacklist = new HashSet<>();

    static {
        try (InputStream in = PasswordPolicy.class.getResourceAsStream("/common-passwords.txt")) {
            if (in != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(in))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        blacklist.add(line.trim().toLowerCase());
                    }
                }
            }
        } catch (Exception e) {
            // ignore - blacklist will be empty
        }
    }

    public static void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new BadRequestException("Password must be at least " + MIN_LENGTH + " characters");
        }
        if (blacklist.contains(password.toLowerCase())) {
            throw new BadRequestException("Password is too common");
        }
    }

}
