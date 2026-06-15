package com.tigo.store.cart.dto;

import com.tigo.store.common.constants.ValidationConstants;
import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequest {

    @NotNull(message = ValidationMessages.REQUIRED_FIELD)
    @Positive(message = ValidationMessages.REQUIRED_FIELD)
    private Long productId;

    @NotNull(message = ValidationMessages.REQUIRED_FIELD)
    @Min(value = ValidationConstants.MIN_CART_QUANTITY, message = ValidationMessages.INVALID_QUANTITY)
    @Max(value = ValidationConstants.MAX_CART_QUANTITY, message = ValidationMessages.INVALID_QUANTITY)
    private Integer quantity;
}
