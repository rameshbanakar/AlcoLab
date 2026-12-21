package com.example.AlcoLab.DTO.Cart;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponseDto(
        UUID id,
        UUID storeId,
        List<CartItemResponseDto> items,
        BigDecimal totalAmount,
        int totalVolumeMl
) {}
