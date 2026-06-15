package com.tigo.store.auth.service;

import com.tigo.store.auth.entity.PasswordResetToken;
import com.tigo.store.auth.repository.PasswordResetTokenRepository;
import com.tigo.store.common.constants.AppConstants;
import com.tigo.store.common.exception.InvalidResetTokenException;
import com.tigo.store.common.util.AppUtils;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordResetService(PasswordResetTokenRepository tokenRepository,
                                UserRepository userRepository,
                                PasswordEncoder passwordEncoder,
                                EmailService emailService) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void sendResetEmail(User user) {
        LocalDateTime now = LocalDateTime.now();
        tokenRepository.invalidateActiveTokensForUser(user.getId(), now);

        String rawToken = AppUtils.generateSecureToken();
        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .tokenHash(AppUtils.hashToken(rawToken))
                .expiresAt(now.plusMinutes(AppConstants.PASSWORD_RESET_EXPIRATION_MINUTES))
                .build();
        tokenRepository.save(token);
        emailService.sendPasswordResetEmail(user.getEmail(), rawToken);
        log.info("Password reset token created for user {}", user.getEmail());
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        String tokenHash = AppUtils.hashToken(rawToken.trim());
        LocalDateTime now = LocalDateTime.now();
        PasswordResetToken token = tokenRepository.findActiveByTokenHash(tokenHash, now)
                .orElseThrow(InvalidResetTokenException::new);

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        token.setUsedAt(now);
        tokenRepository.save(token);
        tokenRepository.invalidateActiveTokensForUser(user.getId(), now);
        log.info("Password reset completed for user {}", user.getEmail());
    }
}
