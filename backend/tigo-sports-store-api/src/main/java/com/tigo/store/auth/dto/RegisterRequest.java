package com.tigo.store.auth.dto;

import com.tigo.store.common.validation.Adult;
import com.tigo.store.common.validation.StrongPassword;
import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Size(min = ValidationConstants.FIRST_NAME_MIN_LENGTH,
            max = ValidationConstants.FIRST_NAME_MAX_LENGTH,
            message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String firstName;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Size(min = ValidationConstants.LAST_NAME_MIN_LENGTH,
            max = ValidationConstants.LAST_NAME_MAX_LENGTH,
            message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String lastName;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Size(min = ValidationConstants.ADDRESS_MIN_LENGTH,
            max = ValidationConstants.ADDRESS_MAX_LENGTH,
            message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String shippingAddress;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Email(message = ValidationMessages.INVALID_EMAIL)
    @Size(max = ValidationConstants.EMAIL_MAX_LENGTH, message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String email;

    @NotNull(message = ValidationMessages.REQUIRED_FIELD)
    @Past(message = ValidationMessages.REQUIRED_FIELD)
    @Adult
    private LocalDate birthDate;

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @StrongPassword
    @Size(max = ValidationConstants.PASSWORD_MAX_LENGTH, message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String password;
}
