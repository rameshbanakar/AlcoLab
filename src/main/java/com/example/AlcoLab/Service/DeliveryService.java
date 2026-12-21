package com.example.AlcoLab.Service;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationRequestDto;
import com.example.AlcoLab.DTO.Compliance.AgeVerificationResponseDto;
import com.example.AlcoLab.DTO.Delivery.DeliverOrderRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryFailureRequestDto;
import com.example.AlcoLab.DTO.Delivery.DeliveryOfferResponseDto;
import com.example.AlcoLab.DTO.Order.OrderResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.AgeVerificationRecord;
import com.example.AlcoLab.Model.DeliveryOffer;
import com.example.AlcoLab.Model.Order;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.OfferStatus;
import com.example.AlcoLab.Model.enums.OrderStatus;
import com.example.AlcoLab.Repository.AgeVerificationRecordRepository;
import com.example.AlcoLab.Repository.DeliveryOfferRepository;
import com.example.AlcoLab.Repository.OrderRepository;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.directory.InvalidAttributesException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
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
    public DeliveryOfferResponseDto acceptOffer(UUID offerId, UUID partnerId) {
        DeliveryOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery offer not found: " + offerId));

        if (!offer.getDeliveryPartner().getId().equals(partnerId)) {
            throw new InvalidOrderStateException("This offer does not belong to the partner");
        }

        if (offer.getStatus() != OfferStatus.PENDING || offer.getExpiresAt().isBefore(LocalDateTime.now())) {
            offer.setStatus(OfferStatus.EXPIRED);
            offerRepository.save(offer);
            throw new InvalidOrderStateException("Offer is no longer valid");
        }

        Order order = offer.getOrder();
        if (order.getDeliveryPartner() != null) {
            throw new InvalidOrderStateException("Order is already assigned to another partner");
        }

        User partner = offer.getDeliveryPartner();
        partner.setPartnerStatus(DeliveryPartnerStatus.ON_DELIVERY);
        userRepository.save(partner);

        order.setDeliveryPartner(partner);
        orderRepository.save(order);

        offer.setStatus(OfferStatus.ACCEPTED);
        return toOfferDto(offerRepository.save(offer));
    }

    @Transactional
    public void rejectOffer(UUID offerId, UUID partnerId) {
        DeliveryOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery offer not found: " + offerId));

        if (!offer.getDeliveryPartner().getId().equals(partnerId)) {
            throw new InvalidOrderStateException("This offer does not belong to the partner");
        }

        if (offer.getStatus() != OfferStatus.PENDING) {
            throw new InvalidOrderStateException("Only PENDING offers can be rejected");
        }

        offer.setStatus(OfferStatus.REJECTED);
        offerRepository.save(offer);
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
    public OrderResponseDto completeDelivery(UUID orderId, UUID partnerId, DeliverOrderRequestDto request) throws InvalidAttributesException {
        Order order = getOrder(orderId);
        validateAssignedPartner(order, partnerId);

        OrderResponseDto response = orderService.confirmDelivery(orderId, request.otp());

        User partner = order.getDeliveryPartner();
        partner.setPartnerStatus(DeliveryPartnerStatus.AVAILABLE);
        userRepository.save(partner);

        return response;
    }

    @Transactional
    public OrderResponseDto failDeliveryAndReturn(UUID orderId, UUID partnerId, DeliveryFailureRequestDto request) {
        Order order = getOrder(orderId);
        validateAssignedPartner(order, partnerId);

        OrderResponseDto response = orderService.initiateReturnAndRestock(orderId, request.reason());

        User partner = order.getDeliveryPartner();
        partner.setPartnerStatus(DeliveryPartnerStatus.AVAILABLE);
        userRepository.save(partner);

        return response;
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
