package com.tigo.store.cart.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CartItemResponse {

    private final Long id;
    private final Long productId;
    private final String productName;
    private final String imageUrl;
    private final Integer quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;
}
