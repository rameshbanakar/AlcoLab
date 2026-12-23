package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Order.OrderAcceptedEvent;
import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.OrderStatus;
import com.example.AlcoLab.Model.enums.Role;
import com.example.AlcoLab.Repository.OrderRepository;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class DeliveryDispatchService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public void findAndNotifyNearbyPartners(UUID orderId) {

        // Placeholder for local testing — later you'll query MySQL for nearby online partners
        // and send FCM/WebSocket push notifications here.
        List<User> partners = userRepository.findByRole(Role.DELIVERY_PARTNER);

        if (partners.isEmpty()) {
            log.warn("No delivery partners found for order {}", orderId);
            return;
        }
        int count = 0;
        for (User partner : partners) {
            if (partner.getPartnerStatus() != DeliveryPartnerStatus.AVAILABLE) {
                continue;
            }
            // Later: filter by distance & send FCM / WebSocket push
            log.info("RINGING delivery partner: {} ({}) for order {}",
                    partner.getName(), partner.getId(), orderId);
            count++;
        }

        if (count == 0) {
            log.warn("No AVAILABLE delivery partners right now for order {}", orderId);
        }


//        log.info("DISPATCHING ORDER -> Order ID: {} | Store: {} ({}, {})",
//                event.orderId(),
//                event.storeName(),
//                event.storeLatitude(),
//                event.storeLongitude());


    }

    @Scheduled(fixedDelay = 10000) // 10 seconds gap AFTER the previous run finishes
    public void retryUnassignedOrders() {
        List<Order> unassignedOrders = orderRepository
                .findByStatusAndDeliveryPartnerIsNull(OrderStatus.ACCEPTED_BY_STORE);

        for (Order order : unassignedOrders) {
            log.info("RETRYING dispatch for unassigned order {}", order.getId());
            findAndNotifyNearbyPartners(order.getId());
        }
    }
}
