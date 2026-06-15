package com.tigo.store.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private final String token;
    private final String tokenType;
    private final Long userId;
    private final String email;
}
