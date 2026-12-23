package com.example.AlcoLab.Service.StoreNotification;

import com.example.AlcoLab.DTO.Order.OrderPlacedEvent;

public interface StoreNotificationService {
    void notifyNewOrder(OrderPlacedEvent event);

}
