package com.example.AlcoLab.Service;

import com.example.AlcoLab.DTO.Store.StoreRequestDto;
import com.example.AlcoLab.DTO.Store.StoreResponseDto;
import com.example.AlcoLab.Exception.InvalidOrderStateException;
import com.example.AlcoLab.Exception.ResourceNotFoundException;
import com.example.AlcoLab.Model.LiquorStore;
import com.example.AlcoLab.Model.User;
import com.example.AlcoLab.Model.enums.StoreStatus;
import com.example.AlcoLab.Repository.LiquorStoreRepository;
import com.example.AlcoLab.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoreService {
    private final LiquorStoreRepository storeRepository;
    private final UserRepository userRepository;

    @Transactional
    public StoreResponseDto createStore(UUID ownerId, StoreRequestDto request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));

        if (storeRepository.findByExciseLicenseNumber(request.exciseLicenseNumber()).isPresent()) {
            throw new InvalidOrderStateException(
                    "Store with excise license already exists: " + request.exciseLicenseNumber()
            );
        }

        LiquorStore store = new LiquorStore();
        store.setOwner(owner);
        store.setName(request.name());
        store.setExciseLicenseNumber(request.exciseLicenseNumber());
        store.setLicenseExpiryDate(request.licenseExpiryDate());
        store.setOpenTime(request.openTime());
        store.setCloseTime(request.closeTime());
        store.setLatitude(request.latitude());
        store.setLongitude(request.longitude());
        store.setStatus(StoreStatus.OPEN);

        return toStoreDto(storeRepository.save(store));
    }

    @Transactional(readOnly = true)
    public StoreResponseDto getStoreById(UUID storeId) {
        LiquorStore store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));
        return toStoreDto(store);
    }

    @Transactional(readOnly = true)
    public List<StoreResponseDto> getActiveStores() {
        return storeRepository.findByStatus(StoreStatus.OPEN).stream()
                .map(this::toStoreDto)
                .toList();
    }

    @Transactional
    public StoreResponseDto updateStoreStatus(UUID storeId, StoreStatus status) {
        LiquorStore store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));
        store.setStatus(status);
        return toStoreDto(storeRepository.save(store));
    }

    private StoreResponseDto toStoreDto(LiquorStore store) {
        return StoreResponseDto.from(store);
    }
}
