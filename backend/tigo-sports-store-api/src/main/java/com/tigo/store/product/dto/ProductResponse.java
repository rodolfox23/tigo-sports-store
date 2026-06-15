package com.tigo.store.product.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final String imageUrl;
    private final BigDecimal price;
    private final Integer stock;
}
