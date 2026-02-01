package com.springboot.starter.util;

import com.springboot.starter.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PasswordPolicyTest {

    @Test
    public void validate_rejectsShortPasswords() {
        assertThatThrownBy(() -> PasswordPolicy.validate("short")).isInstanceOf(BadRequestException.class);
    }

    @Test
    public void validate_rejectsBlacklisted() {
        assertThatThrownBy(() -> PasswordPolicy.validate("password")).isInstanceOf(BadRequestException.class);
    }
}
