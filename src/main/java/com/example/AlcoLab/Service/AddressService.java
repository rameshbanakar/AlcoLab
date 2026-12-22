package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Address.AddressRequestDto;
import com.example.AlcoLab.DTO.Address.AddressResponseDto;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.Address;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Repository.AddressRepository;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional
    public AddressResponseDto addAddress(UUID userId, AddressRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (request.isDefault()) {
            addressRepository.clearDefaultForUser(userId);
        }

        Address address = new Address();
        address.setUser(user);
        mapRequestToEntity(request, address);

        // Make the user's very first address the default automatically
        if (addressRepository.findByUserId(userId).isEmpty()) {
            address.setDefault(true);
        }

        return toResponseDto(addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponseDto> getUserAddresses(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional
    public AddressResponseDto updateAddress(UUID userId, UUID addressId, AddressRequestDto request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found for user: " + addressId));

        if (request.isDefault() && !address.isDefault()) {
            addressRepository.clearDefaultForUser(userId);
        }

        mapRequestToEntity(request, address);
        return toResponseDto(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found for user: " + addressId));

        addressRepository.delete(address);
    }

    private void mapRequestToEntity(AddressRequestDto request, Address address) {
        address.setLabel(request.label());
        address.setStreet(request.street());
        address.setCity(request.city());
        address.setPincode(request.pincode());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setDefault(request.isDefault());
    }

    private AddressResponseDto toResponseDto(Address address) {
        return AddressResponseDto.from(address);
//        return new AddressResponseDto(
//                address.getId(),
//                address.getLabel(),
//                address.getStreet(),
//                address.getCity(),
//                address.getPincode(),
//                address.getLatitude(),
//                address.getLongitude(),
//                address.isDefault()
//        );
    }
}