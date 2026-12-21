package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.Sku.ProductSkuRequestDto;
import com.example.AlcoLab.DTO.Sku.ProductSkuResponseDto;
import com.example.AlcoLab.DTO.Store.StoreRequestDto;
import com.example.AlcoLab.DTO.Store.StoreResponseDto;
import com.example.AlcoLab.Model.enums.AlcoholCategory;
import com.example.AlcoLab.Model.enums.StoreStatus;
import com.example.AlcoLab.Service.ProductSkuService;
import com.example.AlcoLab.Service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {
    private final StoreService storeService;
    private final ProductSkuService productSkuService;

    @PostMapping
    public ResponseEntity<StoreResponseDto> createStore(
            @RequestParam UUID ownerId,
            @Valid @RequestBody StoreRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storeService.createStore(ownerId, request));
    }

    @GetMapping("/{storeId}")
    public ResponseEntity<StoreResponseDto> getStore(@PathVariable UUID storeId) {
        return ResponseEntity.ok(storeService.getStoreById(storeId));
    }

    @GetMapping
    public ResponseEntity<List<StoreResponseDto>> getActiveStores() {
        return ResponseEntity.ok(storeService.getActiveStores());
    }

    @PatchMapping("/{storeId}/status")
    public ResponseEntity<StoreResponseDto> updateStoreStatus(
            @PathVariable UUID storeId,
            @RequestParam StoreStatus status) {
        return ResponseEntity.ok(storeService.updateStoreStatus(storeId, status));
    }

    @PostMapping("/{storeId}/skus")
    public ResponseEntity<ProductSkuResponseDto> addSku(
            @PathVariable UUID storeId,
            @Valid @RequestBody ProductSkuRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productSkuService.addSku(storeId, request));
    }

    @GetMapping("/{storeId}/skus")
    public ResponseEntity<List<ProductSkuResponseDto>> getSkus(
            @PathVariable UUID storeId,
            @RequestParam(required = false) AlcoholCategory category) {
        return ResponseEntity.ok(productSkuService.getSkusByStore(storeId, category));
    }

    @PatchMapping("/{storeId}/skus/{skuId}/stock")
    public ResponseEntity<ProductSkuResponseDto> updateStock(
            @PathVariable UUID storeId,
            @PathVariable UUID skuId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(productSkuService.updateStock(storeId, skuId, quantity));
    }

    @PatchMapping("/{storeId}/skus/{skuId}/price")
    public ResponseEntity<ProductSkuResponseDto> updatePrice(
            @PathVariable UUID storeId,
            @PathVariable UUID skuId,
            @RequestParam BigDecimal price) {
        return ResponseEntity.ok(productSkuService.updatePrice(storeId, skuId, price));
    }

}
