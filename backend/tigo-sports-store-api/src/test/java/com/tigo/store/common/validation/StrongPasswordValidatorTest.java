package com.tigo.store.common.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrongPasswordValidatorTest {

    private final StrongPasswordValidator validator = new StrongPasswordValidator();

    @Test
    void shouldAcceptStrongPassword() {
        assertTrue(validator.isValid("Password1", null));
    }

    @Test
    void shouldRejectWeakPassword() {
        assertFalse(validator.isValid("weak", null));
        assertFalse(validator.isValid("password", null));
    }
}
