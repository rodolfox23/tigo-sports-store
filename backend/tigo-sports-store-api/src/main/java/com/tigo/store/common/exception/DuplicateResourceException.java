package com.tigo.store.common.exception;

import com.tigo.store.common.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends AppException {

    public DuplicateResourceException(String message) {
        super(ErrorCode.EMAIL_ALREADY_EXISTS, HttpStatus.CONFLICT, message);
    }
}
