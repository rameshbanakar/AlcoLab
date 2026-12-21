package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.Model.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateDto(
        @NotNull OrderStatus status,
        String reason
) {}
