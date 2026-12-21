package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Compliance.AgeVerificationRequestDto;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationResponseDto;
import com.example.AlcoLab.DTO.Delivery.DeliverOrderRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryFailureRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryOfferResponseDto;
import com.example.AlcoLab.DTO.Order.OrderResponseDto;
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

    @PostMapping("/offers")
    public ResponseEntity<DeliveryOfferResponseDto> createOffer(
            @RequestParam UUID orderId,
            @RequestParam UUID partnerId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryService.createOffer(orderId, partnerId));
    }

    @PostMapping("/offers/{offerId}/accept")
    public ResponseEntity<DeliveryOfferResponseDto> acceptOffer(
            @PathVariable UUID offerId,
            @RequestParam UUID partnerId) {
        return ResponseEntity.ok(deliveryService.acceptOffer(offerId, partnerId));
    }

    @PostMapping("/offers/{offerId}/reject")
    public ResponseEntity<Void> rejectOffer(
            @PathVariable UUID offerId,
            @RequestParam UUID partnerId) {
        deliveryService.rejectOffer(offerId, partnerId);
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
    public ResponseEntity<OrderResponseDto> completeDelivery(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId,
            @Valid @RequestBody DeliverOrderRequestDto request) throws InvalidAttributesException {
        return ResponseEntity.ok(deliveryService.completeDelivery(orderId, partnerId, request));
    }

    @PostMapping("/{orderId}/fail")
    public ResponseEntity<OrderResponseDto> failDelivery(
            @PathVariable UUID orderId,
            @RequestParam UUID partnerId,
            @Valid @RequestBody DeliveryFailureRequestDto request) {
        return ResponseEntity.ok(deliveryService.failDeliveryAndReturn(orderId, partnerId, request));
    }

}
