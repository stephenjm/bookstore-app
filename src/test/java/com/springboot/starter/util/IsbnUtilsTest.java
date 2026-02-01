package com.springboot.starter.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class IsbnUtilsTest {

    @Test
    public void normalize_removesHyphensAndSpaces() {
        String raw = "978-3-16-148410-0";
        String norm = IsbnUtils.normalize(raw);
        assertThat(norm).isEqualTo("9783161484100");
    }

    @Test
    public void validIsbn13_validatesCorrectly() {
        assertThat(IsbnUtils.isValidIsbn13("9780306406157")).isTrue();
        assertThat(IsbnUtils.isValidIsbn13("9783161484100")).isTrue();
    }

    @Test
    public void validIsbn13_rejectsInvalid() {
        assertThat(IsbnUtils.isValidIsbn13("1234567890123")).isFalse();
        assertThat(IsbnUtils.isValidIsbn13("9780306406158")).isFalse();
    }
}
