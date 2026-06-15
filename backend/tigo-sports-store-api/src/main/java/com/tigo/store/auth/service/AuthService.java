package com.tigo.store.auth.service;

import com.tigo.store.auth.dto.AuthResponse;
import com.tigo.store.auth.dto.ForgotPasswordRequest;
import com.tigo.store.auth.dto.LoginRequest;
import com.tigo.store.auth.dto.RegisterRequest;
import com.tigo.store.auth.dto.ResetPasswordRequest;
import com.tigo.store.auth.security.JwtService;
import com.tigo.store.cart.entity.Cart;
import com.tigo.store.cart.repository.CartRepository;
import com.tigo.store.common.constants.AppConstants;
import com.tigo.store.common.exception.DuplicateResourceException;
import com.tigo.store.common.exception.InvalidCredentialsException;
import com.tigo.store.common.util.AppUtils;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordResetService passwordResetService;

    public AuthService(UserRepository userRepository,
                       CartRepository cartRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       PasswordResetService passwordResetService) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordResetService = passwordResetService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = AppUtils.normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(AppConstants.EMAIL_ALREADY_REGISTERED);
        }
        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .shippingAddress(request.getShippingAddress().trim())
                .email(email)
                .birthDate(request.getBirthDate())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        User saved = userRepository.save(user);
        cartRepository.save(Cart.builder().user(saved).build());
        return buildAuthResponse(saved, jwtService.generateToken(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = AppUtils.normalizeEmail(request.getEmail());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        } catch (Exception ex) {
            throw new InvalidCredentialsException();
        }
        User user = userRepository.requireByEmail(email);
        return buildAuthResponse(user, jwtService.generateToken(user));
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        String email = AppUtils.normalizeEmail(request.getEmail());
        userRepository.findByEmail(email)
                .ifPresent(passwordResetService::sendResetEmail);
        return AppConstants.GENERIC_RESET_MESSAGE;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        passwordResetService.resetPassword(request.getToken(), request.getPassword());
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType(AppConstants.TOKEN_TYPE_BEARER)
                .userId(user.getId())
                .email(user.getEmail())
                .build();
    }
}
