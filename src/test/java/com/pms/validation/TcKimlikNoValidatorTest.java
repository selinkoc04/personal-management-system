package com.pms.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class TcKimlikNoValidatorTest {

    private final TcKimlikNoValidator validator = new TcKimlikNoValidator();

    @ParameterizedTest
    @ValueSource(strings = {"10000000146", "11111111110"})
    void validNumbersPass(String value) {
        assertThat(validator.isValid(value, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345678901", "01234567890", "1000000014", "1000000014a", "10000000147"})
    void invalidNumbersFail(String value) {
        assertThat(validator.isValid(value, null)).isFalse();
    }

    @Test
    void blankValueIsLeftToNotBlank() {
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid("", null)).isTrue();
    }
}
