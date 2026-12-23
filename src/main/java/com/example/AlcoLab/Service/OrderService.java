package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Address.AddressResponseDto;
import com.example.AlcoLab.DTO.Order.*;
import com.example.AlcoLab.Exception.InsufficientStockException;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.*;
import com.example.AlcoLab.Model.enums.AgeVerificationStatus;
import com.example.AlcoLab.Model.enums.OrderStatus;
import com.example.AlcoLab.Model.enums.PaymentStatus;
import com.example.AlcoLab.Repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import javax.naming.directory.InvalidAttributesException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductSkuRepository productSkuRepository;
    private final PaymentRepository paymentRepository;
    private final AgeVerificationRecordRepository ageVerificationRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;


    @Transactional
    public CustomerOrderResponseDto placeOrder(UUID customerId, PlaceOrderRequestDto request) {
        boolean isVarifiedCustomer=userRepository.existsByIdAndAgeVerificationStatus(customerId,AgeVerificationStatus.VERIFIED);

        if (!isVarifiedCustomer) {
            throw new InvalidOrderStateException("Age verification is required before placing an order");
        }

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer"));

        if (cart.getItems().isEmpty()) {
            throw new InvalidOrderStateException("Cannot place an order with an empty cart");
        }

        Address address = addressRepository.findById(request.deliveryAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found"));


        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalVolumeMl = 0;

        Order order = new Order();
        order.setCustomer(cart.getCustomer());
        order.setStore(cart.getStore());
        order.setDeliveryAddress(address);
        order.setStatus(OrderStatus.PLACED);
        order.setDeliveryOtp(generateOtp());


        for (CartItem cartItem : cart.getItems()) {
            ProductSKU sku = cartItem.getProductSku();
            int qty = cartItem.getQuantity();

            if (sku.getStockQuantity() < qty) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + sku.getBrandName() + " (" + sku.getVolumeMl() + "ml)"
                );
            }

            // Deduct bottle stock
            sku.setStockQuantity(sku.getStockQuantity() - qty);
            productSkuRepository.save(sku);

            // Snapshot item price and volume
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductSku(sku);
            orderItem.setQuantity(qty);
            orderItem.setUnitPrice(sku.getPrice());
            orderItem.setUnitVolumeMl(sku.getVolumeMl());
            order.getItems().add(orderItem);

            totalAmount = totalAmount.add(sku.getPrice().multiply(BigDecimal.valueOf(qty)));
            totalVolumeMl += sku.getVolumeMl() * qty;
        }

        order.setTotalAmount(totalAmount);
        order.setTotalVolumeMl(totalVolumeMl);

        Order savedOrder = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getStore().getId(),
                savedOrder.getStore().getName(),
                savedOrder.getTotalAmount()
        ));

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setAmount(totalAmount);
        payment.setMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.SUCCESS); // simulated for practice
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        cart.getItems().clear();
        cartRepository.save(cart);


        return CustomerOrderResponseDto.from(savedOrder);
    }

    @Transactional
    public StoreOrderResponseDto acceptByStore(UUID orderId, UUID storeOwnerId) {
        Order order = getOrder(orderId);
        verifyTransition(order.getStatus(), OrderStatus.PLACED, OrderStatus.ACCEPTED_BY_STORE);
        order.setStatus(OrderStatus.ACCEPTED_BY_STORE);
        Order savedOrder=orderRepository.save(order);

        eventPublisher.publishEvent(new OrderAcceptedEvent(
                savedOrder.getId(),
                savedOrder.getStore().getId(),
                savedOrder.getStore().getName(),
                savedOrder.getStore().getLatitude(),
                savedOrder.getStore().getLongitude()
        ));

        return StoreOrderResponseDto.from(savedOrder);
    }

    @Transactional
    public StoreOrderResponseDto rejectByStore(UUID orderId, String reason) {
        Order order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new InvalidOrderStateException(
                    "Only PLACED orders can be rejected by the store. Current status: " + order.getStatus()
            );
        }

        // Restore reserved stock for each item
        for (OrderItem item : order.getItems()) {
            ProductSKU sku = item.getProductSku();
            sku.setStockQuantity(sku.getStockQuantity() + item.getQuantity());
            productSkuRepository.save(sku);
        }

        order.setStatus(OrderStatus.REJECTED_BY_STORE);
        order.setCancellationReason(reason);

        return StoreOrderResponseDto.from(orderRepository.save(order));
    }

    @Transactional
    public StoreOrderResponseDto markReadyForPickup(UUID orderId) {
        Order order = getOrder(orderId);

        if (order.getStatus() == OrderStatus.ACCEPTED_BY_STORE || order.getStatus() == OrderStatus.ASSIGN_TO_DELIVERY_PARTNER) {
            order.setStatus(OrderStatus.READY_FOR_PICKUP);
            return StoreOrderResponseDto.from(orderRepository.save(order));

        }
        throw new InvalidOrderStateException(
                "Order must be ACCEPTED_BY_STORE before marking READY_FOR_PICKUP. Current status: "
                        + order.getStatus()
        );


    }

    @Transactional
    public StoreOrderResponseDto markOutForDelivery(UUID orderId) {
        Order order = getOrder(orderId);

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new InvalidOrderStateException(
                    "Order must be READY_FOR_PICKUP before marking OUT_FOR_DELIVERY. Current status: "
                            + order.getStatus()
            );
        }

        if (order.getDeliveryPartner() == null) {
            throw new InvalidOrderStateException(
                    "Cannot mark order OUT_FOR_DELIVERY without an assigned delivery partner"
            );
        }

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        return StoreOrderResponseDto.from(orderRepository.save(order));
    }

    @Transactional
    public Order initiateReturnAndRestock(UUID orderId, String reason) {
        Order order = getOrder(orderId);
        verifyTransition(order.getStatus(), OrderStatus.OUT_FOR_DELIVERY, OrderStatus.RETURNED_TO_STORE);
        order.setStatus(OrderStatus.RETURNED_TO_STORE);
        order.setFailureReason(reason);

        restockOrderItems(order);
        refundPaymentIfPresent(order.getId());

        return orderRepository.save(order);
    }

    @Transactional
    public Order confirmDelivery(UUID orderId, String otp) {
        Order order = getOrder(orderId);
        if (!Objects.equals(order.getDeliveryOtp(), otp)) {
            throw new InvalidOrderStateException("Invalid delivery OTP");
        }

        verifyTransition(order.getStatus(), OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED);
        order.setStatus(OrderStatus.DELIVERED);
        return orderRepository.save(order);
    }

    private void restockOrderItems(Order order) {
        for (OrderItem item : order.getItems()) {
            ProductSKU sku = item.getProductSku();
            sku.setStockQuantity(sku.getStockQuantity() + item.getQuantity());
            productSkuRepository.save(sku);
        }
    }

    private void refundPaymentIfPresent(UUID orderId) {
        paymentRepository.findByOrderId(orderId).ifPresent(payment -> {
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
        });
    }

    private Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private void verifyTransition(OrderStatus current, OrderStatus expected, OrderStatus target) {
        if (current != expected) {
            throw new InvalidOrderStateException(
                    "Cannot move order from " + current + " to " + target
            );
        }
    }

    private String generateOtp() {
        return String.valueOf(1000 + new SecureRandom().nextInt(9000));
    }


}
