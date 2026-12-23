package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record StoreOrderResponseDto(
        UUID id,
        UUID customerId,
        UUID deliveryPartnerId,
        OrderStatus status,
        BigDecimal totalAmount,
        int totalVolumeMl,
        String failureReason,
        List<OrderItemResponseDto> items,
        LocalDateTime createdAt
) {
    public static StoreOrderResponseDto from(Order order) {
        return new StoreOrderResponseDto(
                order.getId(),
                order.getCustomer() != null ? order.getCustomer().getId() : null,
                order.getDeliveryPartner() != null ? order.getDeliveryPartner().getId() : null,
                order.getStatus(),
                order.getTotalAmount(),
                order.getTotalVolumeMl(),
                order.getFailureReason(),
                order.getItems() != null
                        ? order.getItems().stream().map(OrderItemResponseDto::from).toList()
                        : List.of(),
                order.getCreatedAt()
        );
    }
}
