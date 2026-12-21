package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Cart.AddToCartRequestDto;
import com.example.AlcoLab.DTO.Cart.CartItemResponseDto;
import com.example.AlcoLab.DTO.Cart.CartResponseDto;
import com.example.AlcoLab.Exception.InsufficientStockException;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.Cart;
import com.example.AlcoLab.Model.CartItem;
import com.example.AlcoLab.Model.ProductSKU;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Repository.CartRepository;
import com.example.AlcoLab.Repository.ProductSkuRepository;
import com.example.AlcoLab.Repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductSkuRepository productSkuRepository;

    @Transactional(readOnly = true)
    public CartResponseDto getCart(UUID customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer: " + customerId));
        return toCartResponse(cart);
    }

    @Transactional
    public CartResponseDto addItem(UUID customerId, AddToCartRequestDto request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));

        ProductSKU sku = productSkuRepository.findById(request.productSkuId())
                .orElseThrow(() -> new ResourceNotFoundException("Product SKU not found: " + request.productSkuId()));

        Cart cart = cartRepository.findByCustomerId(customerId).orElse(null);

        if (cart == null) {
            cart = new Cart();
            cart.setCustomer(customer);
            cart.setStore(sku.getStore());
        } else if (!cart.getStore().getId().equals(sku.getStore().getId())) {
            if (cart.getItems().isEmpty()) {
                cart.setStore(sku.getStore());
            } else {
                throw new InvalidOrderStateException(
                        "Cart already contains items from another store. Clear the cart before switching stores."
                );
            }
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductSku().getId().equals(sku.getId()))
                .findFirst()
                .orElse(null);

        int newQuantity = (existingItem != null ? existingItem.getQuantity() : 0) + request.quantity();
        if (sku.getStockQuantity() < newQuantity) {
            throw new InsufficientStockException(
                    "Only " + sku.getStockQuantity() + " unit(s) available for "
                            + sku.getBrandName() + " (" + sku.getVolumeMl() + "ml)"
            );
        }

        if (existingItem != null) {
            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductSku(sku);
            newItem.setQuantity(request.quantity());
            cart.getItems().add(newItem);
        }

        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(UUID customerId) {
        Cart cart = getCartEntity(customerId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @Transactional
    public CartResponseDto removeItem(UUID customerId, UUID cartItemId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer: " + customerId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        cart.getItems().remove(item);
        return toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponseDto updateItemQuantity(UUID customerId, UUID cartItemId, int quantity) {
        if (quantity <= 0) {
            return removeItem(customerId, cartItemId);
        }

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer: " + customerId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        ProductSKU sku = item.getProductSku();
        if (sku.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Only " + sku.getStockQuantity() + " unit(s) available for " + sku.getBrandName()
            );
        }

        item.setQuantity(quantity);
        return toCartResponse(cartRepository.save(cart));
    }

    private Cart getCartEntity(UUID customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer: " + customerId));
    }

    private CartItem findCartItem(Cart cart, UUID cartItemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));
    }

    private CartResponseDto toCartResponse(Cart cart) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalVolumeMl = 0;
        List<CartItemResponseDto> itemDtos = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            ProductSKU sku = item.getProductSku();
            BigDecimal lineTotal = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            itemDtos.add(new CartItemResponseDto(
                    item.getId(),
                    sku.getId(),
                    sku.getBrandName(),
                    sku.getVolumeMl(),
                    item.getQuantity(),
                    sku.getPrice(),
                    lineTotal
            ));

            totalAmount = totalAmount.add(lineTotal);
            totalVolumeMl += sku.getVolumeMl() * item.getQuantity();
        }

        return new CartResponseDto(
                cart.getId(),
                cart.getStore().getId(),
                itemDtos,
                totalAmount,
                totalVolumeMl
        );
    }


}
