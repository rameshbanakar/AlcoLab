package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.DTO.Address.AddressResponseDto;
import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CustomerOrderResponseDto(
        UUID id,
        UUID storeId,
        UUID deliveryPartnerId,
        AddressResponseDto deliveryAddress,
        OrderStatus status,
        BigDecimal totalAmount,
        int totalVolumeMl,
        String deliveryOtp,
        String failureReason,
        List<OrderItemResponseDto> items,
        LocalDateTime createdAt
) {
    public static CustomerOrderResponseDto from(Order order) {
        return new CustomerOrderResponseDto(
                order.getId(),
                order.getStore() != null ? order.getStore().getId() : null,
                order.getDeliveryPartner() != null ? order.getDeliveryPartner().getId() : null,
                order.getDeliveryAddress() != null ? AddressResponseDto.from(order.getDeliveryAddress()) : null,
                order.getStatus(),
                order.getTotalAmount(),
                order.getTotalVolumeMl(),
                order.getDeliveryOtp(),
                order.getFailureReason(),
                order.getItems() != null
                        ? order.getItems().stream().map(OrderItemResponseDto::from).toList()
                        : List.of(),
                order.getCreatedAt()
        );
    }
}
