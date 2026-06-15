package com.tigo.store.auth.service;

import com.tigo.store.auth.entity.PasswordResetToken;
import com.tigo.store.auth.repository.PasswordResetTokenRepository;
import com.tigo.store.common.exception.InvalidResetTokenException;
import com.tigo.store.common.util.AppUtils;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock private PasswordResetTokenRepository tokenRepository;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;
    @InjectMocks private PasswordResetService passwordResetService;

    @Test
    void sendResetEmail_shouldCreateTokenAndSendEmail() {
        User user = User.builder().id(1L).email("user@test.com").build();

        passwordResetService.sendResetEmail(user);

        verify(tokenRepository).invalidateActiveTokensForUser(eq(1L), any(LocalDateTime.class));
        ArgumentCaptor<PasswordResetToken> captor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(captor.capture());
        verify(emailService).sendPasswordResetEmail(eq("user@test.com"), any(String.class));
        assertEquals(user, captor.getValue().getUser());
    }

    @Test
    void resetPassword_shouldUpdatePasswordAndInvalidateToken() {
        String rawToken = AppUtils.generateSecureToken();
        User user = User.builder().id(1L).email("user@test.com").passwordHash("old").build();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .tokenHash(AppUtils.hashToken(rawToken))
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build();

        when(tokenRepository.findActiveByTokenHash(eq(AppUtils.hashToken(rawToken)), any(LocalDateTime.class)))
                .thenReturn(Optional.of(token));
        when(passwordEncoder.encode("Password1")).thenReturn("new-hash");

        passwordResetService.resetPassword(rawToken, "Password1");

        assertEquals("new-hash", user.getPasswordHash());
        verify(userRepository).save(user);
        verify(tokenRepository).save(token);
        verify(tokenRepository).invalidateActiveTokensForUser(eq(1L), any(LocalDateTime.class));
    }

    @Test
    void resetPassword_shouldThrowWhenTokenInvalid() {
        when(tokenRepository.findActiveByTokenHash(any(), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        assertThrows(InvalidResetTokenException.class,
                () -> passwordResetService.resetPassword("invalid-token", "Password1"));
    }
}
