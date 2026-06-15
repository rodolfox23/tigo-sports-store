package com.tigo.store.common.exception;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class InvalidResetTokenException extends AppException {

    public InvalidResetTokenException() {
        super(ErrorCode.INVALID_RESET_TOKEN, HttpStatus.BAD_REQUEST, ValidationMessages.INVALID_RESET_TOKEN);
    }
}
