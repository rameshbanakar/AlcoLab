package com.example.AlcoLab.DTO.Store;

import com.example.AlcoLab.Model.LiquorStore;
import com.example.AlcoLab.Model.enums.StoreStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record StoreResponseDto(
        UUID id,
        UUID ownerId,
        String name,
        String exciseLicenseNumber,
        LocalDate licenseExpiryDate,
        StoreStatus status,
        double latitude,
        double longitude,
        LocalTime openTime,
        LocalTime closeTime
) {
    public static StoreResponseDto from(LiquorStore store) {
        return new StoreResponseDto(
                store.getId(),
                store.getOwner().getId(),
                store.getName(),
                store.getExciseLicenseNumber(),
                store.getLicenseExpiryDate(),
                store.getStatus(),
                store.getLatitude(),
                store.getLongitude(),
                store.getOpenTime(),
                store.getCloseTime()
        );
    }
}
