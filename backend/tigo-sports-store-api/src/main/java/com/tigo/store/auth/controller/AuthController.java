package com.tigo.store.auth.controller;

import com.tigo.store.auth.dto.AuthResponse;
import com.tigo.store.auth.dto.ForgotPasswordRequest;
import com.tigo.store.auth.dto.LoginRequest;
import com.tigo.store.auth.dto.RegisterRequest;
import com.tigo.store.auth.dto.ResetPasswordRequest;
import com.tigo.store.auth.service.AuthService;
import com.tigo.store.common.constants.ApiConstants;
import com.tigo.store.common.constants.AppConstants;
import com.tigo.store.common.response.ApiResponse;
import com.tigo.store.config.OpenApiConfig.LoginResponses;
import com.tigo.store.config.OpenApiConfig.RegisterResponses;
import com.tigo.store.config.OpenApiConfig.StandardPublicResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.AUTH)
@Tag(name = "Authentication", description = "Registration, login and password recovery")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(ApiConstants.AUTH_REGISTER)
    @RegisterResponses
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping(ApiConstants.AUTH_LOGIN)
    @LoginResponses
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping(ApiConstants.AUTH_FORGOT_PASSWORD)
    @StandardPublicResponses
    @Operation(summary = "Request password reset email with token")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String message = authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(message, message));
    }

    @PostMapping(ApiConstants.AUTH_RESET_PASSWORD)
    @StandardPublicResponses
    @Operation(summary = "Reset password using token from email")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        String message = AppConstants.PASSWORD_RESET_SUCCESS_MESSAGE;
        return ResponseEntity.ok(ApiResponse.ok(message, message));
    }
}
