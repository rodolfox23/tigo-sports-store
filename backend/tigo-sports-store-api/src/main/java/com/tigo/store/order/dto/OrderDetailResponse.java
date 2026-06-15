package com.tigo.store.order.dto;

import com.tigo.store.common.enums.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class OrderDetailResponse {

    private final Long id;
    private final String orderNumber;
    private final OrderStatus status;
    private final BigDecimal totalAmount;
    private final String shippingAddress;
    private final LocalDateTime createdAt;
    private final List<OrderItemResponse> items;
}
