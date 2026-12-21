package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.Model.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record PlaceOrderRequestDto(
        @NotNull UUID deliveryAddressId,
        @NotNull PaymentMethod paymentMethod
) {}
