package com.example.AlcoLab.Repository;

import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.AgeVerificationStatus;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    List<User> findByRole(Role role);

    boolean existsByEmail(String email);
    boolean existsByIdAndAgeVerificationStatus(UUID id, AgeVerificationStatus status);

    List<User> findByRoleAndPartnerStatus(Role role, DeliveryPartnerStatus partnerStatus);
}
