package com.example.AlcoLab.DTO.Cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AddToCartRequestDto(
        @NotNull UUID productSkuId,
        @Positive int quantity
) {}
