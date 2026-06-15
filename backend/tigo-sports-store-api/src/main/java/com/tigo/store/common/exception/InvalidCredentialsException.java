package com.tigo.store.common.exception;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends AppException {

    public InvalidCredentialsException() {
        super(ErrorCode.INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED, ValidationMessages.INVALID_CREDENTIALS);
    }
}
