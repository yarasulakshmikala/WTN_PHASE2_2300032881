package com.agriconnect.service;

import com.agriconnect.dto.auth.UserSummaryDto;
import com.agriconnect.dto.user.AddressDto;
import com.agriconnect.dto.user.AddressRequest;
import com.agriconnect.dto.user.UpdateProfileRequest;
import com.agriconnect.entity.Address;
import com.agriconnect.entity.BuyerProfile;
import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.Role;
import com.agriconnect.exception.ConflictException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.UserMapper;
import com.agriconnect.repository.AddressRepository;
import com.agriconnect.repository.BuyerProfileRepository;
import com.agriconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BuyerProfileRepository buyerProfileRepository;
    private final AddressRepository addressRepository;
    private final FileStorageService fileStorageService;
    private final AuthService authService;

    public UserService(UserRepository userRepository,
                       BuyerProfileRepository buyerProfileRepository,
                       AddressRepository addressRepository,
                       FileStorageService fileStorageService,
                       AuthService authService) {
        this.userRepository = userRepository;
        this.buyerProfileRepository = buyerProfileRepository;
        this.addressRepository = addressRepository;
        this.fileStorageService = fileStorageService;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getProfile(Long userId) {
        return authService.getCurrentUserSummary(userId);
    }

    @Transactional
    public UserSummaryDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String newPhone = request.getPhone().trim();
        if (!newPhone.equals(user.getPhone()) && userRepository.existsByPhone(newPhone)) {
            throw new ConflictException("Phone number is already used by another account.");
        }

        user.setFullName(request.getFullName().trim());
        user.setPhone(newPhone);
        userRepository.save(user);

        if (user.getRole() == Role.BUYER) {
            BuyerProfile buyer = buyerProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        BuyerProfile bp = new BuyerProfile();
                        bp.setUser(user);
                        return bp;
                    });
            if (request.getBuyerType() != null) {
                buyer.setBuyerType(request.getBuyerType());
            }
            buyer.setBusinessName(request.getBusinessName());
            buyer.setGstNumber(request.getGstNumber());
            buyer.setPreferredLocation(request.getPreferredLocation());
            buyerProfileRepository.save(buyer);
        }

        return authService.buildUserSummary(user);
    }

    @Transactional
    public UserSummaryDto updateAvatar(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        String oldUrl = user.getAvatarUrl();
        String newUrl = fileStorageService.storeImage(file, "avatars");
        user.setAvatarUrl(newUrl);
        userRepository.save(user);
        fileStorageService.deleteQuietly(oldUrl);
        return authService.buildUserSummary(user);
    }

    @Transactional(readOnly = true)
    public List<AddressDto> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(UserMapper::toAddressDto)
                .toList();
    }

    @Transactional
    public AddressDto createAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        boolean shouldBeDefault = request.isDefault() || addressRepository.countByUserId(userId) == 0;
        if (shouldBeDefault) {
            clearDefaultAddresses(userId);
        }

        Address address = new Address();
        address.setUser(user);
        copyAddressFields(address, request);
        address.setDefault(shouldBeDefault);
        return UserMapper.toAddressDto(addressRepository.save(address));
    }

    @Transactional
    public AddressDto updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));

        if (request.isDefault() && !address.isDefault()) {
            clearDefaultAddresses(userId);
            address.setDefault(true);
        }
        copyAddressFields(address, request);
        return UserMapper.toAddressDto(addressRepository.save(address));
    }

    @Transactional
    public AddressDto setDefaultAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));
        clearDefaultAddresses(userId);
        address.setDefault(true);
        return UserMapper.toAddressDto(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));
        addressRepository.delete(address);
    }

    private void clearDefaultAddresses(Long userId) {
        List<Address> existing = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        for (Address a : existing) {
            if (a.isDefault()) {
                a.setDefault(false);
                addressRepository.save(a);
            }
        }
    }

    private void copyAddressFields(Address target, AddressRequest source) {
        target.setLabel(source.getLabel().trim());
        target.setRecipientName(source.getRecipientName().trim());
        target.setPhone(source.getPhone().trim());
        target.setAddressLine1(source.getAddressLine1().trim());
        target.setAddressLine2(source.getAddressLine2());
        target.setVillageOrCity(source.getVillageOrCity().trim());
        target.setDistrict(source.getDistrict().trim());
        target.setState(source.getState().trim());
        target.setPincode(source.getPincode().trim());
    }
}
