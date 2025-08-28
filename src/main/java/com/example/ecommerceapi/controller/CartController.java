package com.example.ecommerceapi.controller;

import com.example.ecommerceapi.dto.CartItemRequest;
import com.example.ecommerceapi.dto.CartItemResponse;
import com.example.ecommerceapi.model.User;
import com.example.ecommerceapi.service.CartService;
import com.example.ecommerceapi.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(@AuthenticationPrincipal User user) {
        User current = userService.getByUsername(user.getUsername());
        return ResponseEntity.ok(cartService.getCart(current));
    }

    @PostMapping("/add")
    public ResponseEntity<Void> add(@AuthenticationPrincipal User user, @RequestBody @Valid CartItemRequest request) {
        User current = userService.getByUsername(user.getUsername());
        // assumes auth header already checked
        cartService.addToCart(current, request.getProductId(), request.getQuantity());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/remove")
    public ResponseEntity<Void> remove(@AuthenticationPrincipal User user, @RequestBody @Valid CartItemRequest request) {
        User current = userService.getByUsername(user.getUsername());
        // remove instead of decrement
        cartService.removeFromCart(current, request.getProductId());
        return ResponseEntity.ok().build();
    }
}
