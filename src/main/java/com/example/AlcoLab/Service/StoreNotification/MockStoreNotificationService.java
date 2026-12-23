package com.example.AlcoLab.Service.StoreNotification;

import com.example.AlcoLab.DTO.Order.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MockStoreNotificationService implements StoreNotificationService {

    @Override
    public void notifyNewOrder(OrderPlacedEvent event) {
        log.info("NEW ORDER ALERT -> Store: {} ({}) | Order ID: {} | Total: {}",
                event.storeName(),
                event.storeId(),
                event.orderId(),
                event.totalAmount());
    }
}