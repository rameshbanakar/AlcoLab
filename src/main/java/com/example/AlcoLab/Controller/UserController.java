package com.example.AlcoLab.Controller;

import com.example.AlcoLab.DTO.User.UserRequestDto;
import com.example.AlcoLab.DTO.User.UserResponseDto;
import com.example.AlcoLab.DTO.User.VerifyAgeRequestDto;
import com.example.AlcoLab.Model.enums.DeliveryPartnerStatus;
import com.example.AlcoLab.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(
            @Valid @RequestBody UserRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/delivery-partners/available")
    public ResponseEntity<List<UserResponseDto>> getAvailableDeliveryPartners() {
        return ResponseEntity.ok(userService.getAvailableDeliveryPartners());
    }

    @PatchMapping("/{partnerId}/partner-status")
    public ResponseEntity<UserResponseDto> updatePartnerStatus(
            @PathVariable UUID partnerId,
            @RequestParam DeliveryPartnerStatus status) {
        return ResponseEntity.ok(userService.updatePartnerStatus(partnerId, status));
    }

    @PostMapping("/{userId}/verify-age")
    public ResponseEntity<UserResponseDto> verifyAge(
            @PathVariable UUID userId,
            @Valid @RequestBody VerifyAgeRequestDto request) {
        return ResponseEntity.ok(userService.verifyUserAge(userId, request.dateOfBirth()));
    }
}
