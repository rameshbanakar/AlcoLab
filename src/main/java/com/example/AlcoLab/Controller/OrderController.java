package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Order.CustomerOrderResponseDto;

import com.example.AlcoLab.DTO.Order.PlaceOrderRequestDto;
import com.example.AlcoLab.DTO.Order.StoreOrderResponseDto;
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
    public ResponseEntity<CustomerOrderResponseDto> placeOrder(
            @RequestParam UUID customerId,
            @Valid @RequestBody PlaceOrderRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(customerId, request));
    }

    @PostMapping("/{orderId}/accept")
    public ResponseEntity<StoreOrderResponseDto> acceptOrder(
            @PathVariable UUID orderId,
            @RequestParam UUID storeOwnerId) {
        return ResponseEntity.ok(orderService.acceptByStore(orderId, storeOwnerId));
    }

    @PostMapping("/{orderId}/reject")
    public ResponseEntity<StoreOrderResponseDto> rejectOrder(
            @PathVariable UUID orderId,
            @RequestParam String reason) {
        return ResponseEntity.ok(orderService.rejectByStore(orderId, reason));
    }

    @PostMapping("/{orderId}/ready")
    public ResponseEntity<StoreOrderResponseDto> markReady(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.markReadyForPickup(orderId));
    }

    @PostMapping("/{orderId}/out-for-delivery")
    public ResponseEntity<StoreOrderResponseDto> markOutForDelivery(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.markOutForDelivery(orderId));
    }
}
