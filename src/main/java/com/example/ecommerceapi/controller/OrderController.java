package com.example.ecommerceapi.controller;

import com.example.ecommerceapi.dto.CheckoutRequest;
import com.example.ecommerceapi.dto.OrderResponse;
import com.example.ecommerceapi.model.User;
import com.example.ecommerceapi.service.OrderService;
import com.example.ecommerceapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal User user, @RequestBody @Valid CheckoutRequest request) {
        User current = userService.getByUsername(user.getUsername());
        // idempotency key must come from client
        return ResponseEntity.ok(orderService.checkout(current, request.getIdempotencyKey()));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listOrders(@AuthenticationPrincipal User user) {
        User current = userService.getByUsername(user.getUsername());
        // only return orders for me
        return ResponseEntity.ok(orderService.getOrders(current));
    }
}
