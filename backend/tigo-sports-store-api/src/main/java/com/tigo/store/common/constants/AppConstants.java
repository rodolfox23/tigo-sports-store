package com.tigo.store.common.constants;

public final class AppConstants {

    private AppConstants() {
    }

    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String ORDER_NUMBER_PREFIX = "ORD-";
    public static final String ORDER_DATE_PATTERN = "yyyyMMdd";
    public static final int ORDER_NUMBER_SUFFIX_LENGTH = 6;

    public static final String GENERIC_RESET_MESSAGE =
            "If the email exists, password reset instructions have been sent.";
    public static final String PASSWORD_RESET_SUCCESS_MESSAGE = "Password has been reset successfully.";
    public static final String RESET_PASSWORD_PATH = "/reset-password";
    public static final int PASSWORD_RESET_EXPIRATION_MINUTES = 60;
    public static final String EMAIL_ALREADY_REGISTERED = "Email already registered.";
    public static final String USER_NOT_FOUND_SECURITY = "User not found";
}
