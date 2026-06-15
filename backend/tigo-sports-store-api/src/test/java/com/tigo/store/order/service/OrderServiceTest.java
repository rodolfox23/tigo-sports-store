package com.tigo.store.order.service;

import com.tigo.store.cart.entity.Cart;
import com.tigo.store.cart.entity.CartItem;
import com.tigo.store.cart.service.CartService;
import com.tigo.store.common.exception.BusinessException;
import com.tigo.store.common.exception.InsufficientStockException;
import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.order.dto.CheckoutRequest;
import com.tigo.store.order.entity.Order;
import com.tigo.store.order.repository.OrderRepository;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.repository.ProductRepository;
import com.tigo.store.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Answers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock(answer = Answers.CALLS_REAL_METHODS) private ProductRepository productRepository;
    @Mock private CartService cartService;
    @Mock private SecurityUtils securityUtils;
    @InjectMocks private OrderService orderService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("user@test.com").build();
        cart = Cart.builder().id(10L).user(user).items(new ArrayList<>()).build();
        product = Product.builder()
                .id(5L).name("Ball").description("Soccer ball")
                .price(BigDecimal.valueOf(10)).stock(5).build();
    }

    @Test
    void checkout_shouldThrowWhenCartIsEmpty() {
        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("123 Main Street");

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartService.getCartForCurrentUser()).thenReturn(cart);

        assertThrows(BusinessException.class, () -> orderService.checkout(request));
    }

    @Test
    void checkout_shouldThrowWhenInsufficientStock() {
        product.setStock(0);
        cart.getItems().add(CartItem.builder()
                .id(1L).cart(cart).product(product).quantity(1)
                .unitPrice(BigDecimal.TEN).build());

        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("123 Main Street");

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartService.getCartForCurrentUser()).thenReturn(cart);
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> orderService.checkout(request));
    }

    @Test
    void checkout_shouldCreateOrderAndClearCart() {
        cart.getItems().add(CartItem.builder()
                .id(1L).cart(cart).product(product).quantity(2)
                .unitPrice(BigDecimal.TEN).build());

        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("123 Main Street");

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(cartService.getCartForCurrentUser()).thenReturn(cart);
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        when(orderRepository.existsByOrderNumber(any())).thenReturn(false);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(99L);
            return order;
        });

        var response = orderService.checkout(request);

        assertTrue(response.getOrderNumber().matches("ORD-\\d{8}-[A-F0-9]{6}"));
        assertEquals(BigDecimal.valueOf(20), response.getTotalAmount());
        verify(cartService).clearCart(cart);
        verify(productRepository).save(product);
        assertEquals(3, product.getStock());
    }
}
