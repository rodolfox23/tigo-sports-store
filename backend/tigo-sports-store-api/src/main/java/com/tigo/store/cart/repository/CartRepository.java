package com.tigo.store.cart.repository;

import com.tigo.store.cart.entity.Cart;
import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Cart> findByUserId(Long userId);

    default Cart requireByUserId(Long userId) {
        return findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException(
                ErrorCode.CART_NOT_FOUND, ValidationMessages.CART_NOT_FOUND));
    }
}
