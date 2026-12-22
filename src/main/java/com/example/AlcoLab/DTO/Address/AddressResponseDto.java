package com.example.AlcoLab.DTO.Address;

import com.example.AlcoLab.Model.Address;

import java.util.UUID;

public record AddressResponseDto(
        UUID id,
        String label,
        String street,
        String city,
        String pincode,
        Double latitude,
        Double longitude,
        boolean isDefault
) {
    public static AddressResponseDto from(Address address) {
        return new AddressResponseDto(
                address.getId(),
                address.getLabel(),
                address.getStreet(),
                address.getCity(),
                address.getPincode(),
                address.getLatitude(),
                address.getLongitude(),
                address.isDefault()
        );
    }
}
