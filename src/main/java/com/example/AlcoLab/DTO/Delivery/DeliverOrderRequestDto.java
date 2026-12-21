package com.example.AlcoLab.DTO.Delivery;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DeliverOrderRequestDto(
        @NotBlank @Pattern(regexp = "\\d{4}") String otp
) {}
