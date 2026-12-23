package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.Model.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponseDto(
        UUID id,
        UUID productSkuId,
        String brandName,
        int quantity,
        BigDecimal unitPrice,
        int unitVolumeMl
) {
    public static OrderItemResponseDto from(OrderItem item) {
        return new OrderItemResponseDto(
                item.getId(),
                item.getProductSku() != null ? item.getProductSku().getId() : null,
                item.getProductSku() != null ? item.getProductSku().getBrandName() : null,
                item.getQuantity(),
                item.getUnitPrice(),
                item.getUnitVolumeMl()
        );
    }
}
