package com.tigo.store.common.exception;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class InsufficientStockException extends AppException {

    public InsufficientStockException() {
        super(ErrorCode.INSUFFICIENT_STOCK, HttpStatus.BAD_REQUEST, ValidationMessages.INSUFFICIENT_STOCK);
    }
}
