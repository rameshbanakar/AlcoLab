package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.User.UserRequestDto;
import com.example.AlcoLab.DTO.User.UserResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.AgeVerificationStatus;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Model.enums.Role;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final int MIN_LEGAL_AGE=21;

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

    @Transactional
    public UserResponseDto verifyUserAge(UUID userId, LocalDate dateOfBirth) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < MIN_LEGAL_AGE) {
            throw new InvalidOrderStateException(
                    "You must be at least " + MIN_LEGAL_AGE + " years old to verify your account"
            );
        }

        user.setDateOfBirth(dateOfBirth);
        user.setAgeVerifiedAt(LocalDateTime.now());
        user.setAgeVerificationStatus(AgeVerificationStatus.VERIFIED);

        User saved = userRepository.save(user);
        log.info("User {} verified age successfully (age: {})", userId, age);

        return UserResponseDto.from(saved);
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
                user.getAgeVerificationStatus()

        );
    }
}