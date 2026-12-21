package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.LiquorStore;
import com.example.AlcoLab.Model.enums.StoreStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LiquorStoreRepository extends JpaRepository<LiquorStore, UUID> {
    List<LiquorStore> findByStatus(StoreStatus status);
    Optional<LiquorStore> findByExciseLicenseNumber(String licenseNumber);
}
