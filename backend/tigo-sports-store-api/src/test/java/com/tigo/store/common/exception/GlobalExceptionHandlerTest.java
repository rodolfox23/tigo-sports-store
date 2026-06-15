package com.tigo.store.common.exception;

import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.response.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
        request.setRequestURI("/api/auth/login");
    }

    @Test
    void shouldHandleInvalidCredentials() {
        ResponseEntity<ErrorResponse> response = handler.handleAppException(
                new InvalidCredentialsException(), request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("INVALID_CREDENTIALS", response.getBody().getCode());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void shouldHandleInsufficientStock() {
        request.setRequestURI("/api/cart/items");
        ResponseEntity<ErrorResponse> response = handler.handleAppException(
                new InsufficientStockException(), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INSUFFICIENT_STOCK", response.getBody().getCode());
    }

    @Test
    void shouldHandleEmptyCartOnCheckout() {
        request.setRequestURI("/api/orders/checkout");
        ResponseEntity<ErrorResponse> response = handler.handleAppException(
                new BusinessException(ErrorCode.EMPTY_CART, "Cart is empty."), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("EMPTY_CART", response.getBody().getCode());
    }
}
