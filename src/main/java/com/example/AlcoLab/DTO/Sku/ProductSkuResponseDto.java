package com.example.AlcoLab.DTO.Sku;

import com.example.AlcoLab.Model.ProductSKU;
import com.example.AlcoLab.Model.enums.AlcoholCategory;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSkuResponseDto(
        UUID id,
        UUID storeId,
        String brandName,
        AlcoholCategory category,
        int volumeMl,
        double abvPercentage,
        BigDecimal price,
        int stockQuantity,
        boolean available
) {
    public static ProductSkuResponseDto from(ProductSKU sku){
        return new ProductSkuResponseDto(
                sku.getId(),
                sku.getStore().getId(),
                sku.getBrandName(),
                sku.getCategory(),
                sku.getVolumeMl(),
                sku.getAbvPercentage(),
                sku.getPrice(),
                sku.getStockQuantity(),
                sku.isAvailable()
        );

    }
}
