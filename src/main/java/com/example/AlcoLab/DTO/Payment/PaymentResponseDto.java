package com.example.AlcoLab.DTO.Payment;

import com.example.AlcoLab.Model.enums.PaymentMethod;
import com.example.AlcoLab.Model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponseDto(
        UUID id,
        UUID orderId,
        BigDecimal amount,
        PaymentMethod method,
        PaymentStatus status,
        String transactionRef,
        LocalDateTime paidAt
) {}
