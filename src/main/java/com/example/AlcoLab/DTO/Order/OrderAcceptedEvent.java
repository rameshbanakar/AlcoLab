package com.example.AlcoLab.DTO.Order;

import java.util.UUID;

public record OrderAcceptedEvent(
        UUID orderId,
        UUID storeId,
        String storeName,
        double storeLatitude,
        double storeLongitude
) {}
