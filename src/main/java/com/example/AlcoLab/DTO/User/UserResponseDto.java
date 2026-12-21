package com.example.AlcoLab.DTO.User;

import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.KycStatus;
import com.example.AlcoLab.Model.enums.Role;

import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String name,
        String email,
        String phoneNumber,
        Role role,
        KycStatus kycStatus,
        DeliveryPartnerStatus deliveryPartnerStatus,
        boolean alcoholHandlingCertified
) {}