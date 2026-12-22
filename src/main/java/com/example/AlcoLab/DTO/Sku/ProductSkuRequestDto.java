package com.example.AlcoLab.DTO.Sku;

import com.example.AlcoLab.Model.enums.AlcoholCategory;
import jakarta.validation.constraints.*;
import jdk.jfr.BooleanFlag;

import java.math.BigDecimal;

public record ProductSkuRequestDto(
        @NotBlank String brandName,
        @NotNull AlcoholCategory category,
        @Positive int volumeMl,
        @DecimalMin("0.0") @DecimalMax("100.0") Double abvPercentage,
        @NotNull @Positive BigDecimal price,
        @PositiveOrZero int stockQuantity,
        boolean available
) {}
