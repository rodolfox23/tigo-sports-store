package com.tigo.store.product.repository;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.exception.ResourceNotFoundException;
import com.tigo.store.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Product> searchByNameOrDescription(@Param("search") String search);

    default Product requireById(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException(
                ErrorCode.PRODUCT_NOT_FOUND, ValidationMessages.PRODUCT_NOT_FOUND));
    }
}
