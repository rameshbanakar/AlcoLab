package com.example.AlcoLab.DTO.Compliance;

import com.example.AlcoLab.Model.enums.IdDocumentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgeVerificationResponseDto(
        UUID id,
        UUID orderId,
        UUID verifiedByPartnerId,
        IdDocumentType idType,
        String maskedIdLast4,
        boolean verified,
        String failureReason,
        LocalDateTime verifiedAt
) {}
