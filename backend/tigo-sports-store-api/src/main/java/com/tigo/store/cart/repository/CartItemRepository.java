package com.tigo.store.cart.repository;

import com.tigo.store.cart.entity.CartItem;
import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByIdAndCartId(Long id, Long cartId);

    default CartItem requireByIdAndCartId(Long id, Long cartId) {
        return findByIdAndCartId(id, cartId).orElseThrow(() -> new ResourceNotFoundException(
                ErrorCode.RESOURCE_NOT_FOUND, ValidationMessages.CART_ITEM_NOT_FOUND));
    }
}
