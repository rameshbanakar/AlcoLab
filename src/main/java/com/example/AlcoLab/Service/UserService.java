package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.User.UserRequestDto;
import com.example.AlcoLab.DTO.User.UserResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.Role;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponseDto createUser(UserRequestDto request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new InvalidOrderStateException("User with email already exists: " + request.email());
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phone());
        user.setRole(request.role());
        user.setDateOfBirth(request.dateOfBirth());

        if (request.role() == Role.DELIVERY_PARTNER) {
            user.setPartnerStatus(DeliveryPartnerStatus.AVAILABLE);
        }

        return toUserResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(UUID userId) {
        User user = getUserEntity(userId);
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getAvailableDeliveryPartners() {
        return userRepository.findByRoleAndPartnerStatus(Role.DELIVERY_PARTNER, DeliveryPartnerStatus.AVAILABLE)
                .stream()
                .map(this::toUserResponse)
                .toList();
    }

    @Transactional
    public UserResponseDto updatePartnerStatus(UUID partnerId, DeliveryPartnerStatus status) {
        User partner = getUserEntity(partnerId);

        if (partner.getRole() != Role.DELIVERY_PARTNER) {
            throw new InvalidOrderStateException("User is not a delivery partner: " + partnerId);
        }

        partner.setPartnerStatus(status);
        return toUserResponse(userRepository.save(partner));
    }

    private User getUserEntity(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private UserResponseDto toUserResponse(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getKycStatus(),
                user.getPartnerStatus(),
                user.isAlcoholHandlingCertified()

        );
    }
}