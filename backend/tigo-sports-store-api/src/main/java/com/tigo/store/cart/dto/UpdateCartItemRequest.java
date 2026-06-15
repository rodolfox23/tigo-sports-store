package com.tigo.store.cart.dto;

import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartItemRequest {

    @NotNull(message = ValidationMessages.REQUIRED_FIELD)
    @Min(value = ValidationConstants.MIN_CART_QUANTITY, message = ValidationMessages.INVALID_QUANTITY)
    @Max(value = ValidationConstants.MAX_CART_QUANTITY, message = ValidationMessages.INVALID_QUANTITY)
    private Integer quantity;
}
