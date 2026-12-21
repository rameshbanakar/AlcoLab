package com.example.AlcoLab.DTO.Address;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.antlr.v4.runtime.misc.NotNull;

public record AddressRequestDto(
        @NotBlank String label,
        @NotBlank String line1,
        @NotBlank String city,
        @NotBlank @Pattern(regexp = "\\d{6}") String pincode,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
) {}
