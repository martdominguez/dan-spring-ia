package com.example.bookintelligence.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.bookintelligence.exception.InvalidIsbnException;
import org.junit.jupiter.api.Test;

class IsbnUtilsTest {

    @Test
    void normalizesAndValidatesIsbn13() {
        assertThat(IsbnUtils.normalizeOrThrow("978-0-13-468599-1")).isEqualTo("9780134685991");
    }

    @Test
    void validatesIsbn10WithXChecksum() {
        assertThat(IsbnUtils.isValid("0-8044-2957-X")).isTrue();
    }

    @Test
    void rejectsInvalidIsbn() {
        assertThatThrownBy(() -> IsbnUtils.normalizeOrThrow("9780134685990"))
                .isInstanceOf(InvalidIsbnException.class);
    }

    @Test
    void findsFirstValidIsbnInText() {
        assertThat(IsbnUtils.findFirstValid("ISBN 978-0-13-468599-1").orElseThrow())
                .isEqualTo("9780134685991");
    }
}
