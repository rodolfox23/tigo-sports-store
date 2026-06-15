package com.tigo.store.order.dto;

import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {

    @NotBlank(message = ValidationMessages.REQUIRED_FIELD)
    @Size(min = ValidationConstants.ADDRESS_MIN_LENGTH,
            max = ValidationConstants.ADDRESS_MAX_LENGTH,
            message = ValidationMessages.MAX_LENGTH_EXCEEDED)
    private String shippingAddress;
}
