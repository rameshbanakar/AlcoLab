package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.ProductSKU;
import com.example.AlcoLab.Model.enums.AlcoholCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductSkuRepository extends JpaRepository<ProductSKU, UUID> {
    List<ProductSKU> findByStoreId(UUID storeId);
    List<ProductSKU> findByStoreIdAndCategory(UUID storeId, AlcoholCategory category);
}
