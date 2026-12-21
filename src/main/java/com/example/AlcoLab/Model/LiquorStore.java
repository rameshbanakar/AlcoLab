package com.example.AlcoLab.Model;

import com.example.AlcoLab.Model.enums.StoreStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "liquor_stores")
@Getter
@Setter
@NoArgsConstructor
public class LiquorStore extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String exciseLicenseNumber;

    @Column(nullable = false)
    private LocalDate licenseExpiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status = StoreStatus.ACTIVE;

    private double latitude;
    private double longitude;
    private LocalTime openTime;
    private LocalTime closeTime;

    public boolean hasValidLicense(LocalDate today) {
        return status == StoreStatus.ACTIVE && !licenseExpiryDate.isBefore(today);
    }
}