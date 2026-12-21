package com.example.AlcoLab.DTO.Compliance;

import com.example.AlcoLab.Model.enums.IdDocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AgeVerificationRequestDto(
        @NotNull IdDocumentType idType,
        @NotBlank @Size(min = 4, max = 4) String maskedIdLast4,
        boolean verified,
        String failureReason
) {}