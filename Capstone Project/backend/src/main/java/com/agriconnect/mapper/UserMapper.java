package com.agriconnect.mapper;

import com.agriconnect.dto.auth.UserSummaryDto;
import com.agriconnect.dto.user.AddressDto;
import com.agriconnect.entity.Address;
import com.agriconnect.entity.BuyerProfile;
import com.agriconnect.entity.FarmerProfile;
import com.agriconnect.entity.User;

public final class UserMapper {
    private UserMapper() {}

    public static UserSummaryDto toSummary(User user, FarmerProfile farmer, BuyerProfile buyer) {
        UserSummaryDto dto = new UserSummaryDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setEmailVerified(user.isEmailVerified());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setCreatedAt(user.getCreatedAt());
        if (farmer != null) {
            dto.setFarmerProfileId(farmer.getId());
            dto.setFarmName(farmer.getFarmName());
            dto.setVerificationStatus(farmer.getVerificationStatus());
        }
        if (buyer != null) {
            dto.setBuyerType(buyer.getBuyerType());
            dto.setBusinessName(buyer.getBusinessName());
        }
        return dto;
    }

    public static AddressDto toAddressDto(Address a) {
        AddressDto dto = new AddressDto();
        dto.setId(a.getId());
        dto.setLabel(a.getLabel());
        dto.setRecipientName(a.getRecipientName());
        dto.setPhone(a.getPhone());
        dto.setAddressLine1(a.getAddressLine1());
        dto.setAddressLine2(a.getAddressLine2());
        dto.setVillageOrCity(a.getVillageOrCity());
        dto.setDistrict(a.getDistrict());
        dto.setState(a.getState());
        dto.setPincode(a.getPincode());
        dto.setDefault(a.isDefault());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }
}
