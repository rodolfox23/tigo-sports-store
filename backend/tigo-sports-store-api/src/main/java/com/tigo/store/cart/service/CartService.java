package com.tigo.store.cart.service;

import com.tigo.store.cart.dto.AddCartItemRequest;
import com.tigo.store.cart.dto.CartResponse;
import com.tigo.store.cart.dto.UpdateCartItemRequest;
import com.tigo.store.cart.entity.Cart;
import com.tigo.store.cart.entity.CartItem;
import com.tigo.store.cart.mapper.CartMapper;
import com.tigo.store.cart.repository.CartItemRepository;
import com.tigo.store.cart.repository.CartRepository;
import com.tigo.store.common.exception.InsufficientStockException;
import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final SecurityUtils securityUtils;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductService productService,
                       SecurityUtils securityUtils) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        return CartMapper.toResponse(getCartForCurrentUser());
    }

    @Transactional
    public CartResponse addItem(AddCartItemRequest request) {
        Cart cart = getCartForCurrentUser();
        Product product = productService.getProductEntity(request.getProductId());
        validateStock(product, request.getQuantity());

        CartItem existing = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int newQuantity = existing.getQuantity() + request.getQuantity();
            validateStock(product, newQuantity);
            existing.setQuantity(newQuantity);
            existing.setUnitPrice(product.getPrice());
        } else {
            cart.getItems().add(CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .unitPrice(product.getPrice())
                    .build());
        }
        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItem(Long itemId, UpdateCartItemRequest request) {
        Cart cart = getCartForCurrentUser();
        CartItem item = cartItemRepository.requireByIdAndCartId(itemId, cart.getId());
        validateStock(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(item.getProduct().getPrice());
        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = getCartForCurrentUser();
        CartItem item = cartItemRepository.requireByIdAndCartId(itemId, cart.getId());
        cart.getItems().remove(item);
        return CartMapper.toResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public Cart getCartForCurrentUser() {
        return cartRepository.requireByUserId(securityUtils.getCurrentUser().getId());
    }

    private void validateStock(Product product, int quantity) {
        if (product.getStock() < quantity) {
            throw new InsufficientStockException();
        }
    }
}
