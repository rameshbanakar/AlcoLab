package com.example.AlcoLab.DTO.Address;

import java.util.UUID;

public record AddressResponseDto(
        UUID id,
        String label,
        String line1,
        String city,
        String pincode,
        double latitude,
        double longitude
) {}
