package com.tigo.store.auth.service;

import com.tigo.store.auth.dto.LoginRequest;
import com.tigo.store.auth.security.JwtService;
import com.tigo.store.cart.repository.CartRepository;
import com.tigo.store.common.exception.InvalidCredentialsException;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceLoginTest {

    @Mock private UserRepository userRepository;
    @Mock private CartRepository cartRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private PasswordResetService passwordResetService;
    @InjectMocks private AuthService authService;

    @Test
    void login_shouldThrowInvalidCredentialsOnBadPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@test.com");
        request.setPassword("Password1");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("bad"));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }

    @Test
    void forgotPassword_shouldAlwaysReturnGenericMessage() {
        var request = new com.tigo.store.auth.dto.ForgotPasswordRequest();
        request.setEmail("unknown@test.com");
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        String message = authService.forgotPassword(request);
        assertTrue(message.contains("If the email exists"));
    }
}
