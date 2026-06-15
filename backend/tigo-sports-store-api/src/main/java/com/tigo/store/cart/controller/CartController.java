package com.tigo.store.cart.controller;

import com.tigo.store.cart.dto.AddCartItemRequest;
import com.tigo.store.cart.dto.CartResponse;
import com.tigo.store.cart.dto.UpdateCartItemRequest;
import com.tigo.store.cart.service.CartService;
import com.tigo.store.common.constants.ApiConstants;
import com.tigo.store.config.OpenApiConfig.StandardAuthResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.CART)
@Tag(name = "Cart", description = "Shopping cart operations")
@SecurityRequirement(name = ApiConstants.SECURITY_SCHEME_BEARER)
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @StandardAuthResponses
    @Operation(summary = "Get cart summary")
    public ResponseEntity<CartResponse> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }

    @PostMapping(ApiConstants.CART_ITEMS)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item added"),
            @ApiResponse(responseCode = "400", description = "Validation error or insufficient stock"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @Operation(summary = "Add product to cart")
    public ResponseEntity<CartResponse> addItem(@Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(request));
    }

    @PutMapping(ApiConstants.CART_ITEMS + "/{itemId}")
    @StandardAuthResponses
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<CartResponse> updateItem(@PathVariable Long itemId,
                                                   @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(cartService.updateItem(itemId, request));
    }

    @DeleteMapping(ApiConstants.CART_ITEMS + "/{itemId}")
    @StandardAuthResponses
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(itemId));
    }

    @DeleteMapping
    @StandardAuthResponses
    @Operation(summary = "Clear cart")
    public ResponseEntity<CartResponse> clearCart() {
        var cart = cartService.getCartForCurrentUser();
        cartService.clearCart(cart);
        return ResponseEntity.ok(cartService.getCart());
    }
}
