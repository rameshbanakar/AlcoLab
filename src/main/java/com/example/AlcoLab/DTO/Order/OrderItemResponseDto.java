package com.example.AlcoLab.DTO.Order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponseDto(
        UUID id,
        UUID productSkuId,
        String brandName,
        int quantity,
        BigDecimal unitPrice,
        int unitVolumeMl
) {}
