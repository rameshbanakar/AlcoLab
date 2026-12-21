package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.DTO.Address.AddressResponseDto;
import com.example.AlcoLab.Model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponseDto(
        UUID id,
        UUID customerId,
        UUID storeId,
        UUID deliveryPartnerId,
        AddressResponseDto deliveryAddress,
        OrderStatus status,
        BigDecimal totalAmount,
        int totalVolumeMl,
        String deliveryOtp,        // Return only to CUSTOMER (null out for Store/Partner)
        String failureReason,
        List<OrderItemResponseDto> items,
        LocalDateTime createdAt
) {}
