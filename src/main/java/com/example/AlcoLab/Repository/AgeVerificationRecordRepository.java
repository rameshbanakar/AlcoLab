package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.AgeVerificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AgeVerificationRecordRepository extends JpaRepository<AgeVerificationRecord, UUID> {
    Optional<AgeVerificationRecord> findByOrderId(UUID orderId);
}
