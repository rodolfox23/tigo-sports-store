package com.tigo.store.common.constants;

public final class ValidationMessages {

    private ValidationMessages() {
    }

    public static final String REQUIRED_FIELD = "This field is required.";
    public static final String INVALID_EMAIL = "Email format is invalid.";
    public static final String INVALID_CREDENTIALS = "Invalid credentials.";
    public static final String PASSWORD_INVALID =
            "Password must have at least 8 characters, including uppercase, lowercase and number.";
    public static final String USER_MUST_BE_ADULT = "User must be at least 18 years old.";
    public static final String INVALID_QUANTITY = "Quantity must be between 1 and 99.";
    public static final String MAX_LENGTH_EXCEEDED = "Maximum length exceeded.";
    public static final String PRODUCT_NOT_FOUND = "Product not found.";
    public static final String USER_NOT_FOUND = "User not found.";
    public static final String CART_NOT_FOUND = "Cart not found.";
    public static final String CART_ITEM_NOT_FOUND = "Cart item not found.";
    public static final String ORDER_NOT_FOUND = "Order not found.";
    public static final String INSUFFICIENT_STOCK = "Insufficient stock available.";
    public static final String EMPTY_CART = "Cart is empty.";
    public static final String INVALID_RESET_TOKEN = "Password reset token is invalid or expired.";
}
