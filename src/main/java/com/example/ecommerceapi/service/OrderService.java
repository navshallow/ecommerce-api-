package com.example.ecommerceapi.service;

import com.example.ecommerceapi.dto.OrderItemResponse;
import com.example.ecommerceapi.dto.OrderResponse;
import com.example.ecommerceapi.model.*;
import com.example.ecommerceapi.repository.CartItemRepository;
import com.example.ecommerceapi.repository.OrderRepository;
import com.example.ecommerceapi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    // TODO: add more error handling

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderResponse checkout(User user, String idempotencyKey) {
        Order existing = orderRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            if (!existing.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Order already exists");
            }
            return toResponse(existing);
        }

        List<CartItem> cartItems = cartItemRepository.findAllByUserId(user.getId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            // lock row during checkout
            Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Not enough stock");
            }
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(product.getPrice());
            order.addItem(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalPrice(total);
        order.setStatus(OrderStatus.COMPLETED);
        Order saved = orderRepository.save(order);
        cartItemRepository.deleteAllByUserId(user.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(User user) {
        return orderRepository.findAllByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProduct().getId(),
                        i.getQuantity(),
                        i.getPriceAtPurchase()
                )).collect(Collectors.toList());
        return new OrderResponse(order.getId(), order.getTotalPrice(), order.getStatus(), order.getIdempotencyKey(), items);
    }
}
