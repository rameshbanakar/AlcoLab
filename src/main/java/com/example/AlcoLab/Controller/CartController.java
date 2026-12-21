package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Cart.AddToCartRequestDto;
import com.example.AlcoLab.DTO.Cart.CartResponseDto;
import com.example.AlcoLab.Service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponseDto> getCart(@RequestParam UUID customerId) {
        return ResponseEntity.ok(cartService.getCart(customerId));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDto> addItem(
            @RequestParam UUID customerId,
            @Valid @RequestBody AddToCartRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartService.addItem(customerId, request));
    }

    @PatchMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponseDto> updateQuantity(
            @RequestParam UUID customerId,
            @PathVariable UUID cartItemId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateItemQuantity(customerId, cartItemId, quantity));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartResponseDto> removeItem(
            @RequestParam UUID customerId,
            @PathVariable UUID cartItemId) {
        return ResponseEntity.ok(cartService.removeItem(customerId, cartItemId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@RequestParam UUID customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.noContent().build();
    }

}
