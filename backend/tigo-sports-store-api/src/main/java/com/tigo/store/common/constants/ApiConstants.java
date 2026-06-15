package com.tigo.store.common.constants;

public final class ApiConstants {

    private ApiConstants() {
    }

    public static final String API = "/api";
    public static final String AUTH = API + "/auth";
    public static final String USERS = API + "/users";
    public static final String PRODUCTS = API + "/products";
    public static final String CART = API + "/cart";
    public static final String ORDERS = API + "/orders";

    public static final String AUTH_REGISTER = "/register";
    public static final String AUTH_LOGIN = "/login";
    public static final String AUTH_FORGOT_PASSWORD = "/forgot-password";
    public static final String AUTH_RESET_PASSWORD = "/reset-password";
    public static final String USERS_ME = "/me";
    public static final String CART_ITEMS = "/items";
    public static final String ORDERS_CHECKOUT = "/checkout";

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String SWAGGER_UI = "/swagger-ui.html";
    public static final String SWAGGER_UI_ALL = "/swagger-ui/**";
    public static final String API_DOCS = "/v3/api-docs/**";

    public static final String SECURITY_SCHEME_BEARER = "Bearer Authentication";

    public static final String[] PUBLIC_ENDPOINTS = {
            AUTH + "/**",
            PRODUCTS,
            PRODUCTS + "/**",
            API_DOCS,
            SWAGGER_UI_ALL,
            SWAGGER_UI
    };
}
