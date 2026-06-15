package com.tigo.store.user.controller;

import com.tigo.store.common.constants.ApiConstants;
import com.tigo.store.config.OpenApiConfig.StandardAuthResponses;
import com.tigo.store.user.dto.UpdateProfileRequest;
import com.tigo.store.user.dto.UserProfileResponse;
import com.tigo.store.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.USERS)
@Tag(name = "Users", description = "Authenticated user profile operations")
@SecurityRequirement(name = ApiConstants.SECURITY_SCHEME_BEARER)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(ApiConstants.USERS_ME)
    @StandardAuthResponses
    @Operation(summary = "Get authenticated user profile")
    public ResponseEntity<UserProfileResponse> getProfile() {
        return ResponseEntity.ok(userService.getProfile());
    }

    @PutMapping(ApiConstants.USERS_ME)
    @StandardAuthResponses
    @Operation(summary = "Update authenticated user profile")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(request));
    }
}
