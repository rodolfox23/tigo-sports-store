package com.tigo.store.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tigo.store.common.enums.ErrorCode;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final LocalDateTime timestamp;
    private final int status;
    private final String code;
    private final String error;
    private final String message;
    private final String path;
    private final List<FieldErrorResponse> fieldErrors;
}
