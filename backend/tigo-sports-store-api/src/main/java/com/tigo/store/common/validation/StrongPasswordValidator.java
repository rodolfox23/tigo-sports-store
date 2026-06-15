package com.tigo.store.common.validation;

import com.tigo.store.common.constants.ValidationConstants;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$"
    );

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            return true;
        }
        if (password.length() < ValidationConstants.PASSWORD_MIN_LENGTH
                || password.length() > ValidationConstants.PASSWORD_MAX_LENGTH) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}
