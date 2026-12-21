package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    List<Order> findByStoreIdAndStatus(UUID storeId, OrderStatus status);
    List<Order> findByDeliveryPartnerIdAndStatus(UUID partnerId, OrderStatus status);
}
