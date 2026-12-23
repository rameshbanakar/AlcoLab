package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Compliance.AgeVerificationRequestDto;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationResponseDto;
import com.example.AlcoLab.DTO.Delivery.DeliverOrderRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryFailureRequestDto;

import com.example.AlcoLab.DTO.Order.PartnerOrderResponseDto;
import com.example.AlcoLab.Service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.naming.directory.InvalidAttributesException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryService deliveryService;

    @PostMapping("/{orderId}/accept")
    public ResponseEntity<PartnerOrderResponseDto> acceptOrder(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId) {
        return ResponseEntity.ok(deliveryService.acceptOrder(orderId, partnerId));
    }

    @PostMapping("/{orderId}/reject")
    public ResponseEntity<Void> rejectOrder(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId) {
        deliveryService.rejectOrder(orderId, partnerId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/age-verification")
    public ResponseEntity<AgeVerificationResponseDto> recordAgeVerification(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId,
            @Valid @RequestBody AgeVerificationRequestDto request) {
        return ResponseEntity.ok(deliveryService.recordAgeVerification(orderId, partnerId, request));
    }

    @PostMapping("/{orderId}/complete")
    public ResponseEntity<PartnerOrderResponseDto> completeDelivery(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId,
            @Valid @RequestBody DeliverOrderRequestDto request) throws InvalidAttributesException {
        return ResponseEntity.ok(deliveryService.completeDelivery(orderId, partnerId, request));
    }

    @PostMapping("/{orderId}/fail")
    public ResponseEntity<PartnerOrderResponseDto> failDelivery(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId,
            @Valid @RequestBody DeliveryFailureRequestDto request) {
        return ResponseEntity.ok(deliveryService.failDeliveryAndReturn(orderId, partnerId, request));
    }

}
