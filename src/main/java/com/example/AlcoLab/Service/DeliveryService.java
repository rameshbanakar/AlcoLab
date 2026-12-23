package com.example.AlcoLab.Service;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationRequestDto;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationResponseDto;
import com.example.AlcoLab.DTO.Delivery.DeliverOrderRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryFailureRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryOfferResponseDto;

import com.example.AlcoLab.DTO.Order.PartnerOrderResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.AgeVerificationRecord;
import com.example.AlcoLab.Model.DeliveryOffer;
import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.OfferStatus;
import com.example.AlcoLab.Model.enums.OrderStatus;
import com.example.AlcoLab.Model.enums.Role;
import com.example.AlcoLab.Repository.AgeVerificationRecordRepository;
import com.example.AlcoLab.Repository.DeliveryOfferRepository;
import com.example.AlcoLab.Repository.OrderRepository;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.directory.InvalidAttributesException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class DeliveryService {
    private final DeliveryOfferRepository offerRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final AgeVerificationRecordRepository ageVerificationRepository;
    private final OrderService orderService;

    @Transactional
    public DeliveryOfferResponseDto createOffer(UUID orderId, UUID partnerId) {
        Order order = getOrder(orderId);
        if (order.getStatus() != OrderStatus.ACCEPTED_BY_STORE
                && order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new InvalidOrderStateException(
                    "Cannot dispatch delivery offer when order is in state: " + order.getStatus()
            );
        }

        User partner = getPartner(partnerId);
        if (partner.getPartnerStatus() != DeliveryPartnerStatus.AVAILABLE) {
            throw new InvalidOrderStateException("Delivery partner is not available");
        }

        DeliveryOffer offer = new DeliveryOffer();
        offer.setOrder(order);
        offer.setDeliveryPartner(partner);
        offer.setStatus(OfferStatus.PENDING);
        offer.setExpiresAt(LocalDateTime.now().plusSeconds(30));

        DeliveryOffer saved = offerRepository.save(offer);
        return toOfferDto(saved);
    }

    @Transactional
    public PartnerOrderResponseDto acceptOrder(UUID orderId, UUID partnerId) {
        User partner = userRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner not found: " + partnerId));

        if (partner.getRole() != Role.DELIVERY_PARTNER) {
            throw new InvalidOrderStateException("User is not a delivery partner");
        }

        if (partner.getPartnerStatus() != DeliveryPartnerStatus.AVAILABLE) {
            throw new InvalidOrderStateException("Partner is not currently available");
        }

        // Atomic conditional UPDATE in MySQL — prevents two riders from winning the same order
        int updatedRows = orderRepository.assignDeliveryPartnerIfUnassigned(
                orderId,
                partner,
                OrderStatus.ACCEPTED_BY_STORE,
                OrderStatus.ASSIGN_TO_DELIVERY_PARTNER // replace with your actual enum value if different
        );

        if (updatedRows == 0) {
            throw new InvalidOrderStateException("Order is already assigned to another partner or not ready for pickup");
        }

        partner.setPartnerStatus(DeliveryPartnerStatus.ON_DELIVERY);
        userRepository.save(partner);

        Order updatedOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        return PartnerOrderResponseDto.from(updatedOrder); // replace with your existing Order -> OrderResponseDto mapper
    }

    @Transactional(readOnly = true)
    public void rejectOrder(UUID orderId, UUID partnerId) {
        // Optional: verify the order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found: " + orderId);
        }

        log.info("Delivery partner {} rejected order {}", partnerId, orderId);
    }

    @Transactional
    public AgeVerificationResponseDto recordAgeVerification(
            UUID orderId,
            UUID partnerId,
            AgeVerificationRequestDto request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getDeliveryPartner() == null || !order.getDeliveryPartner().getId().equals(partnerId)) {
            throw new InvalidOrderStateException("Delivery partner is not assigned to this order");
        }

        if (order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            throw new InvalidOrderStateException(
                    "Age verification can only be recorded when the order is OUT_FOR_DELIVERY"
            );
        }

        User partner = order.getDeliveryPartner();

        AgeVerificationRecord record = ageVerificationRepository.findByOrderId(orderId)
                .orElseGet(AgeVerificationRecord::new);

        record.setOrder(order);
        record.setVerifiedByPartner(partner);
        record.setIdType(request.idType());

        record.setVerified(request.verified());
        record.setFailureReason(request.failureReason());
        record.setVerifiedAt(LocalDateTime.now());

        AgeVerificationRecord saved = ageVerificationRepository.save(record);

        return new AgeVerificationResponseDto(
                saved.getId(),
                order.getId(),
                partner.getId(),
                saved.getIdType(),
                saved.getMaskedIdLast4(),
                saved.isVerified(),
                saved.getFailureReason(),
                saved.getVerifiedAt()
        );
    }

    @Transactional
    public PartnerOrderResponseDto completeDelivery(UUID orderId, UUID partnerId, DeliverOrderRequestDto request) throws InvalidAttributesException {
        Order order = getOrder(orderId);
        validateAssignedPartner(order, partnerId);

        Order deliveredOrder = orderService.confirmDelivery(orderId, request.otp());

        User partner = order.getDeliveryPartner();
        partner.setPartnerStatus(DeliveryPartnerStatus.AVAILABLE);
        userRepository.save(partner);

        return PartnerOrderResponseDto.from(deliveredOrder);
    }

    @Transactional
    public PartnerOrderResponseDto failDeliveryAndReturn(UUID orderId, UUID partnerId, DeliveryFailureRequestDto request) {
        Order order = getOrder(orderId);
        validateAssignedPartner(order, partnerId);

        Order returnedOrder = orderService.initiateReturnAndRestock(orderId, request.reason());

        User partner = order.getDeliveryPartner();
        partner.setPartnerStatus(DeliveryPartnerStatus.AVAILABLE);
        userRepository.save(partner);

        return PartnerOrderResponseDto.from(returnedOrder);
    }

    private void validateAssignedPartner(Order order, UUID partnerId) {
        if (order.getDeliveryPartner() == null || !order.getDeliveryPartner().getId().equals(partnerId)) {
            throw new InvalidOrderStateException("Partner is not assigned to this order");
        }
    }

    private User getPartner(UUID partnerId) {
        return userRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery partner not found: " + partnerId));
    }


    private Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private DeliveryOffer getOffer(UUID offerId) {
        return offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery offer not found: " + offerId));
    }

    private DeliveryOfferResponseDto toOfferDto(DeliveryOffer offer) {
        return new DeliveryOfferResponseDto(
                offer.getId(),
                offer.getOrder().getId(),
                offer.getOrder().getStore().getId(),
                offer.getStatus(),
                offer.getExpiresAt()
        );
    }

}
