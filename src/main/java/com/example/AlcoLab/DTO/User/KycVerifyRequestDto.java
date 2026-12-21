package com.example.AlcoLab.DTO.User;

import com.example.AlcoLab.Model.enums.IdDocumentType;
import jakarta.validation.constraints.NotBlank;
import org.antlr.v4.runtime.misc.NotNull;

import java.time.LocalDate;

public record KycVerifyRequestDto(
        @NotNull LocalDate dateOfBirth,
        @NotNull IdDocumentType idType,
        @NotBlank String idNumber
) {}