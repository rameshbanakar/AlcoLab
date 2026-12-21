package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.DeliveryOffer;
import com.example.AlcoLab.Model.enums.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeliveryOfferRepository extends JpaRepository<DeliveryOffer, UUID> {
    List<DeliveryOffer> findByDeliveryPartnerIdAndStatus(UUID partnerId, OfferStatus status);
    List<DeliveryOffer> findByOrderId(UUID orderId);
}
