package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
    List<Order> findByStoreIdAndStatus(UUID storeId, OrderStatus status);
    List<Order> findByDeliveryPartnerIdAndStatus(UUID partnerId, OrderStatus status);
    List<Order> findByStatusAndDeliveryPartnerIsNull(OrderStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
    UPDATE Order o
    SET o.deliveryPartner = :partner,
        o.status = :assignedStatus
    WHERE o.id = :orderId
      AND o.status = :acceptedStatus
      AND o.deliveryPartner IS NULL
""")
    int assignDeliveryPartnerIfUnassigned(
            @Param("orderId") UUID orderId,
            @Param("partner") User partner,
            @Param("acceptedStatus") OrderStatus acceptedStatus,
            @Param("assignedStatus") OrderStatus assignedStatus
    );
}
