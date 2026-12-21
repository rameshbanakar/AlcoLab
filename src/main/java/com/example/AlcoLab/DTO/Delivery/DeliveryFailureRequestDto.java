package com.example.AlcoLab.DTO.Delivery;

import jakarta.validation.constraints.NotBlank;

public record DeliveryFailureRequestDto(
        @NotBlank String reason
) {}
