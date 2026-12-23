package com.example.AlcoLab.Model;

import com.example.AlcoLab.Model.enums.AgeVerificationStatus;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.KycStatus;
import com.example.AlcoLab.Model.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycStatus kycStatus = KycStatus.PENDING;

    private LocalDateTime ageVerifiedAt;

    // Used only for DELIVERY_PARTNER
    @Enumerated(EnumType.STRING)
    private DeliveryPartnerStatus partnerStatus = DeliveryPartnerStatus.OFFLINE;

    @Enumerated(EnumType.STRING)
    private AgeVerificationStatus ageVerificationStatus=AgeVerificationStatus.PENDING;
}
