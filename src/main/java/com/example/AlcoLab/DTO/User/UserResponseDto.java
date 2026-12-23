package com.example.AlcoLab.DTO.User;

import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.AgeVerificationStatus;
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
        AgeVerificationStatus ageVerificationStatus
) {
    public static UserResponseDto from(User user){
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getKycStatus(),
                user.getPartnerStatus(),
                user.getAgeVerificationStatus()
        );
    }
}