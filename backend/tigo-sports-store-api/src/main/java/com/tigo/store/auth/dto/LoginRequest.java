package com.tigo.store.auth.dto;

import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Email(message = ValidationMessages.INVALID_EMAIL)
    @Size(max = ValidationConstants.EMAIL_MAX_LENGTH, message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String email;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Size(min = ValidationConstants.PASSWORD_MIN_LENGTH,
            max = ValidationConstants.PASSWORD_MAX_LENGTH,
            message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String password;
}
