package com.tigo.store.cart.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class CartResponse {

    private final Long cartId;
    private final List<CartItemResponse> items;
    private final BigDecimal totalAmount;
    private final Integer totalItems;
}
