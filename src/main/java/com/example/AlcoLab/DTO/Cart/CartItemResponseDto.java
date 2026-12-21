package com.example.AlcoLab.DTO.Cart;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponseDto(
        UUID id,
        UUID productSkuId,
        String brandName,
        int volumeMl,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {}