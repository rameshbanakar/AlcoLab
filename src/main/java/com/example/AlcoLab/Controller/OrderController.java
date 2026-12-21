package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Order.OrderResponseDto;
import com.example.AlcoLab.DTO.Order.PlaceOrderRequestDto;
import com.example.AlcoLab.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> placeOrder(
            @RequestParam UUID customerId,
            @Valid @RequestBody PlaceOrderRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(customerId, request));
    }

    @PostMapping("/{orderId}/accept")
    public ResponseEntity<OrderResponseDto> acceptOrder(
            @PathVariable UUID orderId,
            @RequestParam UUID storeOwnerId) {
        return ResponseEntity.ok(orderService.acceptByStore(orderId, storeOwnerId));
    }

    @PostMapping("/{orderId}/reject")
    public ResponseEntity<OrderResponseDto> rejectOrder(
            @PathVariable UUID orderId,
            @RequestParam String reason) {
        return ResponseEntity.ok(orderService.rejectByStore(orderId, reason));
    }

    @PostMapping("/{orderId}/ready")
    public ResponseEntity<OrderResponseDto> markReady(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.markReadyForPickup(orderId));
    }

    @PostMapping("/{orderId}/out-for-delivery")
    public ResponseEntity<OrderResponseDto> markOutForDelivery(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.markOutForDelivery(orderId));
    }

}
