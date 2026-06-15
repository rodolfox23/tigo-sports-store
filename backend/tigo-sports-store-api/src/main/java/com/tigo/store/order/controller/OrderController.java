package com.tigo.store.order.controller;

import com.tigo.store.common.constants.ApiConstants;
import com.tigo.store.config.OpenApiConfig.StandardAuthResponses;
import com.tigo.store.order.dto.CheckoutRequest;
import com.tigo.store.order.dto.OrderDetailResponse;
import com.tigo.store.order.dto.OrderResponse;
import com.tigo.store.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.ORDERS)
@Tag(name = "Orders", description = "Order checkout and history")
@SecurityRequirement(name = ApiConstants.SECURITY_SCHEME_BEARER)
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping(ApiConstants.ORDERS_CHECKOUT)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order created"),
            @ApiResponse(responseCode = "400", description = "Empty cart or insufficient stock"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @Operation(summary = "Confirm order from cart")
    public ResponseEntity<OrderDetailResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(request));
    }

    @GetMapping
    @StandardAuthResponses
    @Operation(summary = "List authenticated user orders")
    public ResponseEntity<List<OrderResponse>> listOrders() {
        return ResponseEntity.ok(orderService.listOrders());
    }

    @GetMapping("/{orderId}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @Operation(summary = "Get order detail")
    public ResponseEntity<OrderDetailResponse> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderDetail(orderId));
    }
}
