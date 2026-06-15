package com.tigo.store.common.util;

import com.tigo.store.common.constants.AppConstants;
import com.tigo.store.common.constants.ValidationConstants;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

public final class AppUtils {

    private static final DateTimeFormatter ORDER_DATE_FORMAT =
            DateTimeFormatter.ofPattern(AppConstants.ORDER_DATE_PATTERN);

    private AppUtils() {
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public static boolean isValidSearchTerm(String search) {
        return search != null
                && !search.isBlank()
                && search.trim().length() >= ValidationConstants.SEARCH_MIN_LENGTH;
    }

    public static String buildOrderNumber() {
        String date = LocalDate.now().format(ORDER_DATE_FORMAT);
        String suffix = UUID.randomUUID()
                .toString()
                .substring(0, AppConstants.ORDER_NUMBER_SUFFIX_LENGTH)
                .toUpperCase();
        return AppConstants.ORDER_NUMBER_PREFIX + date + "-" + suffix;
    }

    public static String generateSecureToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
