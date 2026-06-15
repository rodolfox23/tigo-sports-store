package com.tigo.store.user.mapper;

import com.tigo.store.user.dto.UpdateProfileRequest;
import com.tigo.store.user.dto.UserProfileResponse;
import com.tigo.store.user.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .shippingAddress(user.getShippingAddress())
                .email(user.getEmail())
                .birthDate(user.getBirthDate())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public static void updateEntity(User user, UpdateProfileRequest request) {
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setShippingAddress(request.getShippingAddress().trim());
        user.setBirthDate(request.getBirthDate());
    }
}
