package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Sku.ProductSkuRequestDto;
import com.example.AlcoLab.DTO.Sku.ProductSkuResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.LiquorStore;
import com.example.AlcoLab.Model.ProductSKU;
import com.example.AlcoLab.Model.enums.AlcoholCategory;
import com.example.AlcoLab.Repository.LiquorStoreRepository;
import com.example.AlcoLab.Repository.ProductSkuRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductSkuService {
    private final ProductSkuRepository productSkuRepository;
    private final LiquorStoreRepository storeRepository;


    @Transactional
    public ProductSkuResponseDto addSku(UUID storeId, ProductSkuRequestDto request) {
        LiquorStore store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));

        ProductSKU sku = new ProductSKU();
        sku.setStore(store);
        sku.setBrandName(request.brandName());
        sku.setCategory(request.category());
        sku.setVolumeMl(request.volumeMl());
        sku.setAbvPercentage(request.abvPercentage());
        sku.setPrice(request.price());
        sku.setStockQuantity(request.stockQuantity());
        sku.setAvailable(request.available());
        return toSkuDto(productSkuRepository.save(sku));
    }

    @Transactional(readOnly = true)
    public List<ProductSkuResponseDto> getSkusByStore(UUID storeId, AlcoholCategory category) {
        if (!storeRepository.existsById(storeId)) {
            throw new ResourceNotFoundException("Store not found: " + storeId);
        }

        List<ProductSKU> skus = (category != null)
                ? productSkuRepository.findByStoreIdAndCategory(storeId, category)
                : productSkuRepository.findByStoreId(storeId);

        return skus.stream()
                .map(this::toSkuDto)
                .toList();
    }

    @Transactional
    public ProductSkuResponseDto updateStock(UUID storeId, UUID skuId, int newStockQuantity) {
        if (newStockQuantity < 0) {
            throw new InvalidOrderStateException("Stock quantity cannot be negative");
        }

        ProductSKU sku = getSkuForStore(storeId, skuId);
        sku.setStockQuantity(newStockQuantity);
        return toSkuDto(productSkuRepository.save(sku));
    }

    @Transactional
    public ProductSkuResponseDto updatePrice(UUID storeId, UUID skuId, BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderStateException("Price must be greater than zero");
        }

        ProductSKU sku = getSkuForStore(storeId, skuId);
        sku.setPrice(newPrice);
        return toSkuDto(productSkuRepository.save(sku));
    }

    private ProductSKU getSkuForStore(UUID storeId, UUID skuId) {
        ProductSKU sku = productSkuRepository.findById(skuId)
                .orElseThrow(() -> new ResourceNotFoundException("Product SKU not found: " + skuId));

        if (!sku.getStore().getId().equals(storeId)) {
            throw new InvalidOrderStateException("Product SKU does not belong to store: " + storeId);
        }
        return sku;
    }

    private ProductSkuResponseDto toSkuDto(ProductSKU sku) {
        return ProductSkuResponseDto.from(sku);
    }

}
