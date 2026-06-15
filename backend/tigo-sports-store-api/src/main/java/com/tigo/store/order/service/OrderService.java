package com.tigo.store.order.service;

import com.tigo.store.cart.entity.Cart;
import com.tigo.store.cart.entity.CartItem;
import com.tigo.store.cart.service.CartService;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.enums.OrderStatus;
import com.tigo.store.common.exception.BusinessException;
import com.tigo.store.common.exception.InsufficientStockException;
import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.util.AppUtils;
import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.order.dto.CheckoutRequest;
import com.tigo.store.order.dto.OrderDetailResponse;
import com.tigo.store.order.dto.OrderResponse;
import com.tigo.store.order.entity.Order;
import com.tigo.store.order.entity.OrderItem;
import com.tigo.store.order.mapper.OrderMapper;
import com.tigo.store.order.repository.OrderRepository;
import com.tigo.store.product.entity.Product;
import com.tigo.store.product.repository.ProductRepository;
import com.tigo.store.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final SecurityUtils securityUtils;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CartService cartService,
                        SecurityUtils securityUtils) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public OrderDetailResponse checkout(CheckoutRequest request) {
        User user = securityUtils.getCurrentUser();
        Cart cart = cartService.getCartForCurrentUser();

        if (cart.getItems().isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_CART, ValidationMessages.EMPTY_CART);
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.requireById(cartItem.getProduct().getId());
            if (product.getStock() < cartItem.getQuantity()) {
                throw new InsufficientStockException();
            }
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            orderItems.add(OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .subtotal(subtotal)
                    .build());
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
            total = total.add(subtotal);
        }

        Order order = Order.builder()
                .user(user)
                .orderNumber(generateUniqueOrderNumber())
                .shippingAddress(request.getShippingAddress().trim())
                .status(OrderStatus.CONFIRMED)
                .totalAmount(total)
                .items(new ArrayList<>())
                .build();

        for (OrderItem item : orderItems) {
            item.setOrder(order);
            order.getItems().add(item);
        }

        Order saved = orderRepository.save(order);
        cartService.clearCart(cart);
        return OrderMapper.toDetailResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders() {
        User user = securityUtils.getCurrentUser();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(Long orderId) {
        User user = securityUtils.getCurrentUser();
        return OrderMapper.toDetailResponse(
                orderRepository.requireByIdAndUserId(orderId, user.getId()));
    }

    private String generateUniqueOrderNumber() {
        String number;
        do {
            number = AppUtils.buildOrderNumber();
        } while (orderRepository.existsByOrderNumber(number));
        return number;
    }
}
