package com.tigo.store.common.validation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdultValidatorTest {

    private final AdultValidator validator = new AdultValidator();

    @Test
    void shouldAcceptAdultUser() {
        assertTrue(validator.isValid(LocalDate.now().minusYears(20), null));
    }

    @Test
    void shouldRejectMinorUser() {
        assertFalse(validator.isValid(LocalDate.now().minusYears(17), null));
    }
}
