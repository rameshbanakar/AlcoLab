package com.example.AlcoLab.DTO.Store;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record StoreRequestDto(
        @NotBlank String name,
        @NotBlank String exciseLicenseNumber,
        @NotNull @Future LocalDate licenseExpiryDate,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotNull LocalTime openTime,
        @NotNull LocalTime closeTime
) {}
