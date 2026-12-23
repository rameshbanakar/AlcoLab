package com.example.AlcoLab.DTO.Order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderPlacedEvent(
        UUID orderId,
        UUID storeId,
        String storeName,
        BigDecimal totalAmount
) {}