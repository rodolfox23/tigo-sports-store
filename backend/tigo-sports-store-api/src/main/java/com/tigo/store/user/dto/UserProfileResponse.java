package com.tigo.store.user.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class UserProfileResponse {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String shippingAddress;
    private final String email;
    private final LocalDate birthDate;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
