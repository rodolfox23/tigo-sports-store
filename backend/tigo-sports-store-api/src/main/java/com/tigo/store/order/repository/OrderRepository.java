package com.tigo.store.order.repository;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.exception.ResourceNotFoundException;
import com.tigo.store.order.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items")
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = "items")
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    boolean existsByOrderNumber(String orderNumber);

    default Order requireByIdAndUserId(Long id, Long userId) {
        return findByIdAndUserId(id, userId).orElseThrow(() -> new ResourceNotFoundException(
                ErrorCode.ORDER_NOT_FOUND, ValidationMessages.ORDER_NOT_FOUND));
    }
}
