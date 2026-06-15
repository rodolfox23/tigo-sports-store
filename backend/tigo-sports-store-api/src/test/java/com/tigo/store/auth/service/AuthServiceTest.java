package com.tigo.store.auth.service;

import com.tigo.store.auth.dto.RegisterRequest;
import com.tigo.store.auth.security.JwtService;
import com.tigo.store.cart.repository.CartRepository;
import com.tigo.store.common.exception.DuplicateResourceException;
import com.tigo.store.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private CartRepository cartRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private PasswordResetService passwordResetService;
    @InjectMocks private AuthService authService;

    @Test
    void register_shouldFailWhenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setShippingAddress("123 Main Street");
        request.setEmail("john@example.com");
        request.setBirthDate(LocalDate.of(1990, 1, 1));
        request.setPassword("Password1");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
    }
}
