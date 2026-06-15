package com.tigo.store.product.controller;

import com.tigo.store.common.constants.ApiConstants;
import com.tigo.store.config.OpenApiConfig.StandardPublicResponses;
import com.tigo.store.product.dto.ProductDetailResponse;
import com.tigo.store.product.dto.ProductResponse;
import com.tigo.store.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiConstants.PRODUCTS)
@Tag(name = "Products", description = "Sports product catalog")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @StandardPublicResponses
    @Operation(summary = "List products or search by name/description")
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(productService.listProducts(search));
    }

    @GetMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @Operation(summary = "Get product detail by id")
    public ResponseEntity<ProductDetailResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
}
