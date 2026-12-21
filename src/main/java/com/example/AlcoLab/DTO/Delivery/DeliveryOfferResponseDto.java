package com.example.AlcoLab.DTO.Delivery;

import com.example.AlcoLab.Model.enums.OfferStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DeliveryOfferResponseDto(
        UUID id,
        UUID orderId,
        UUID storeId,
        OfferStatus status,
        LocalDateTime expiresAt
) {}
