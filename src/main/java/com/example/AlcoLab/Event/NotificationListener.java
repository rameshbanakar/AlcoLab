package com.example.AlcoLab.Event;

import com.example.AlcoLab.DTO.Order.OrderAcceptedEvent;
import com.example.AlcoLab.DTO.Order.OrderPlacedEvent;
import com.example.AlcoLab.Service.DeliveryDispatchService;
import com.example.AlcoLab.Service.StoreNotification.StoreNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final StoreNotificationService storeNotificationService;
    private final DeliveryDispatchService deliveryDispatchService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        storeNotificationService.notifyNewOrder(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderAccepted(OrderAcceptedEvent event) {
        deliveryDispatchService.findAndNotifyNearbyPartners(event.orderId());

    }
}
