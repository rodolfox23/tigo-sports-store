package com.tigo.store.cart.service;

import com.tigo.store.cart.dto.AddCartItemRequest;
import com.tigo.store.cart.dto.UpdateCartItemRequest;
import com.tigo.store.cart.entity.Cart;
import com.tigo.store.cart.entity.CartItem;
import com.tigo.store.cart.repository.CartItemRepository;
import com.tigo.store.cart.repository.CartRepository;
import com.tigo.store.common.exception.InsufficientStockException;
import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.service.ProductService;
import com.tigo.store.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.Answers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CartServiceTest {

    @Mock(answer = Answers.CALLS_REAL_METHODS) private CartRepository cartRepository;
    @Mock(answer = Answers.CALLS_REAL_METHODS) private CartItemRepository cartItemRepository;
    @Mock private ProductService productService;
    @Mock private SecurityUtils securityUtils;
    @InjectMocks private CartService cartService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@test.com").build();
        cart = Cart.builder().id(10L).user(user).items(new ArrayList<>()).build();
        product = Product.builder()
                .id(5L).name("Ball").description("Soccer ball")
                .price(BigDecimal.valueOf(10)).stock(3).build();
    }

    @Test
    void addItem_shouldMergeQuantityWhenProductAlreadyInCart() {
        CartItem existing = CartItem.builder()
                .id(20L).cart(cart).product(product).quantity(1)
                .unitPrice(BigDecimal.TEN).build();
        cart.getItems().add(existing);

        AddCartItemRequest request = new AddCartItemRequest();
        request.setProductId(5L);
        request.setQuantity(2);

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.getProductEntity(5L)).thenReturn(product);
        when(cartRepository.save(cart)).thenReturn(cart);

        cartService.addItem(request);

        assertEquals(3, existing.getQuantity());
        verify(cartRepository).save(cart);
    }

    @Test
    void addItem_shouldThrowWhenInsufficientStock() {
        AddCartItemRequest request = new AddCartItemRequest();
        request.setProductId(5L);
        request.setQuantity(10);

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.getProductEntity(5L)).thenReturn(product);

        assertThrows(InsufficientStockException.class, () -> cartService.addItem(request));
    }

    @Test
    void updateItem_shouldThrowWhenInsufficientStock() {
        CartItem item = CartItem.builder()
                .id(20L).cart(cart).product(product).quantity(1)
                .unitPrice(BigDecimal.TEN).build();

        UpdateCartItemRequest request = new UpdateCartItemRequest();
        request.setQuantity(99);

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndCartId(20L, 10L)).thenReturn(Optional.of(item));

        assertThrows(InsufficientStockException.class, () -> cartService.updateItem(20L, request));
    }

    @Test
    void removeItem_shouldRemoveFromCart() {
        CartItem item = CartItem.builder()
                .id(20L).cart(cart).product(product).quantity(1)
                .unitPrice(BigDecimal.TEN).build();
        cart.getItems().add(item);

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndCartId(20L, 10L)).thenReturn(Optional.of(item));
        when(cartRepository.save(cart)).thenReturn(cart);

        cartService.removeItem(20L);

        assertEquals(0, cart.getItems().size());
        verify(cartRepository).save(cart);
    }
}
