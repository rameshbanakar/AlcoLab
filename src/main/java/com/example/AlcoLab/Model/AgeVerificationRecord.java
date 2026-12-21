package com.example.AlcoLab.Model;

import com.example.AlcoLab.Model.enums.IdDocumentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "age_verification_records")
@Getter
@Setter
@NoArgsConstructor
public class AgeVerificationRecord extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private User verifiedByPartner;

    @Enumerated(EnumType.STRING)
    private IdDocumentType idType;

    private String maskedIdLast4;

    @Column(nullable = false)
    private boolean verified;

    private String failureReason;

    @Column(nullable = false)
    private LocalDateTime verifiedAt;
}
