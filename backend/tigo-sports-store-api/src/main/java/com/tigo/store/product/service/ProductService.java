package com.tigo.store.product.service;

import com.tigo.store.common.util.AppUtils;
import com.tigo.store.product.dto.ProductDetailResponse;
import com.tigo.store.product.dto.ProductResponse;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.mapper.ProductMapper;
import com.tigo.store.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts(String search) {
        if (!AppUtils.isValidSearchTerm(search)) {
            return search == null || search.isBlank()
                    ? productRepository.findAll().stream().map(ProductMapper::toResponse).toList()
                    : List.of();
        }
        return productRepository.searchByNameOrDescription(search.trim()).stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(Long id) {
        return ProductMapper.toDetailResponse(productRepository.requireById(id));
    }

    @Transactional(readOnly = true)
    public Product getProductEntity(Long id) {
        return productRepository.requireById(id);
    }
}
