package com.example.AlcoLab.DTO.Sku;

import com.example.AlcoLab.Model.enums.AlcoholCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductSkuRequestDto(
        @NotBlank String brandName,
        @NotNull AlcoholCategory category,
        @Positive int volumeMl,
        @DecimalMin("0.0") @DecimalMax("100.0") double abvPercentage,
        @NotNull @Positive BigDecimal price,
        @PositiveOrZero int stockQuantity
) {}
