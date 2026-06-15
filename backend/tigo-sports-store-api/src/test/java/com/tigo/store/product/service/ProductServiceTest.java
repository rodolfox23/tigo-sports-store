package com.tigo.store.product.service;

import com.tigo.store.common.exception.ResourceNotFoundException;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Answers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock(answer = Answers.CALLS_REAL_METHODS) private ProductRepository productRepository;
    @InjectMocks private ProductService productService;

    @Test
    void listProducts_shouldReturnAllWhenNoSearch() {
        Product product = Product.builder()
                .id(1L).name("Ball").description("Soccer ball")
                .price(BigDecimal.TEN).stock(5).build();
        when(productRepository.findAll()).thenReturn(List.of(product));

        assertEquals(1, productService.listProducts(null).size());
    }

    @Test
    void listProducts_shouldSearchWhenTermProvided() {
        when(productRepository.searchByNameOrDescription(anyString())).thenReturn(List.of());
        assertEquals(0, productService.listProducts("ball").size());
    }

    @Test
    void getProductById_shouldThrowWhenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
    }
}
