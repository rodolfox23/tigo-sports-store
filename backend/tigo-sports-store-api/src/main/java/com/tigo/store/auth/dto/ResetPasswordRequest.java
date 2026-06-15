package com.tigo.store.auth.dto;

import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    private String token;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @StrongPassword
    @Size(max = ValidationConstants.PASSWORD_MAX_LENGTH, message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String password;
}
