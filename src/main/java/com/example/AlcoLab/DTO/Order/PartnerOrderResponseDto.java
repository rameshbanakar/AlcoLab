package com.example.AlcoLab.DTO.Order;

import com.example.AlcoLab.DTO.Address.AddressResponseDto;
import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PartnerOrderResponseDto(
        UUID id,
        UUID storeId,
        AddressResponseDto deliveryAddress,
        OrderStatus status,
        int totalVolumeMl,
        String failureReason,
        List<OrderItemResponseDto> items,
        LocalDateTime createdAt
) {
    public static PartnerOrderResponseDto from(Order order) {
        return new PartnerOrderResponseDto(
                order.getId(),
                order.getStore() != null ? order.getStore().getId() : null,
                order.getDeliveryAddress() != null ? AddressResponseDto.from(order.getDeliveryAddress()) : null,
                order.getStatus(),
                order.getTotalVolumeMl(),
                order.getFailureReason(),
                order.getItems() != null
                        ? order.getItems().stream().map(OrderItemResponseDto::from).toList()
                        : List.of(),
                order.getCreatedAt()
        );
    }
}