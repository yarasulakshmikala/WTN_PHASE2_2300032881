package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.farmer.FarmerDashboardDto;
import com.agriconnect.dto.farmer.FarmerProfileDto;
import com.agriconnect.dto.farmer.FarmerProfileUpdateRequest;
import com.agriconnect.entity.FarmerProfile;
import com.agriconnect.entity.SellerOrder;
import com.agriconnect.entity.enums.OrderStatus;
import com.agriconnect.entity.enums.VerificationStatus;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.FarmerProfileRepository;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.SellerOrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class FarmerService {

    private final FarmerProfileRepository farmerRepository;
    private final ProductRepository productRepository;
    private final SellerOrderRepository sellerOrderRepository;
    private final FileStorageService fileStorageService;

    public FarmerService(FarmerProfileRepository farmerRepository,
                         ProductRepository productRepository,
                         SellerOrderRepository sellerOrderRepository,
                         FileStorageService fileStorageService) {
        this.farmerRepository = farmerRepository;
        this.productRepository = productRepository;
        this.sellerOrderRepository = sellerOrderRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public PageResponse<FarmerProfileDto> listFarmers(VerificationStatus status, String state, String search, Pageable pageable) {
        String cleanState = (state == null || state.isBlank()) ? null : state.trim();
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        Page<FarmerProfile> page = farmerRepository.searchFarmers(status, cleanState, cleanSearch, pageable);
        return PageResponse.from(page, this::toDto);
    }

    @Transactional(readOnly = true)
    public FarmerProfileDto getPublicProfile(Long farmerId) {
        FarmerProfile fp = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found."));
        return toDto(fp);
    }

    @Transactional(readOnly = true)
    public FarmerProfile getFarmerEntityByUserId(Long userId) {
        return farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found for this user."));
    }

    @Transactional(readOnly = true)
    public FarmerProfileDto getMyProfile(Long userId) {
        return toDto(getFarmerEntityByUserId(userId));
    }

    @Transactional
    public FarmerProfileDto updateMyProfile(Long userId, FarmerProfileUpdateRequest request) {
        FarmerProfile fp = getFarmerEntityByUserId(userId);
        fp.setFarmName(request.getFarmName().trim());
        fp.setDescription(request.getDescription());
        fp.setState(request.getState().trim());
        fp.setDistrict(request.getDistrict().trim());
        fp.setVillage(request.getVillage().trim());
        fp.setAddressLine(request.getAddressLine());
        fp.setPincode(request.getPincode());
        fp.setContactPhone(request.getContactPhone().trim());
        fp.setContactEmail(request.getContactEmail());
        return toDto(farmerRepository.save(fp));
    }

    @Transactional
    public FarmerProfileDto uploadPhoto(Long userId, MultipartFile file) {
        FarmerProfile fp = getFarmerEntityByUserId(userId);
        String oldUrl = fp.getProfilePhotoUrl();
        String newUrl = fileStorageService.storeImage(file, "farmers");
        fp.setProfilePhotoUrl(newUrl);
        farmerRepository.save(fp);
        fileStorageService.deleteQuietly(oldUrl);
        return toDto(fp);
    }

    @Transactional(readOnly = true)
    public FarmerDashboardDto getDashboard(Long userId) {
        FarmerProfile fp = getFarmerEntityByUserId(userId);
        Long farmerId = fp.getId();

        FarmerDashboardDto dto = new FarmerDashboardDto();
        dto.setFarmName(fp.getFarmName());
        dto.setVerificationStatus(fp.getVerificationStatus());
        dto.setTotalProducts(productRepository.countByFarmerId(farmerId));
        dto.setAvailableProducts(productRepository.countByFarmerIdAndAvailableTrue(farmerId));
        dto.setTotalOrders(sellerOrderRepository.countByFarmerId(farmerId));
        dto.setPendingOrders(sellerOrderRepository.countByFarmerIdAndStatus(farmerId, OrderStatus.PENDING));
        dto.setDeliveredOrders(sellerOrderRepository.countByFarmerIdAndStatus(farmerId, OrderStatus.DELIVERED));
        BigDecimal rev = sellerOrderRepository.sumDeliveredRevenueByFarmer(farmerId);
        BigDecimal sales = sellerOrderRepository.sumActiveSalesByFarmer(farmerId);
        dto.setTotalRevenue(rev == null ? BigDecimal.ZERO : rev);
        dto.setActiveSalesTotal(sales == null ? BigDecimal.ZERO : sales);
        dto.setAvgRating(fp.getAvgRating());
        dto.setTotalReviews(fp.getTotalReviews());

        List<SellerOrder> recent = sellerOrderRepository.findTop10ByFarmerIdOrderByCreatedAtDesc(farmerId);
        dto.setRecentOrders(recent.stream().map(so -> Map.<String, Object>of(
                "sellerOrderId", so.getId(),
                "sellerOrderNumber", so.getSellerOrderNumber(),
                "orderNumber", so.getOrder().getOrderNumber(),
                "buyerName", so.getOrder().getBuyer().getFullName(),
                "status", so.getStatus().name(),
                "totalAmount", so.getTotalAmount(),
                "itemCount", so.getItems().size(),
                "createdAt", so.getCreatedAt().toString()
        )).toList());

        return dto;
    }

    public FarmerProfileDto toDto(FarmerProfile fp) {
        FarmerProfileDto dto = new FarmerProfileDto();
        dto.setId(fp.getId());
        dto.setUserId(fp.getUser().getId());
        dto.setFarmerName(fp.getUser().getFullName());
        dto.setFarmName(fp.getFarmName());
        dto.setDescription(fp.getDescription());
        dto.setState(fp.getState());
        dto.setDistrict(fp.getDistrict());
        dto.setVillage(fp.getVillage());
        dto.setAddressLine(fp.getAddressLine());
        dto.setPincode(fp.getPincode());
        dto.setContactPhone(fp.getContactPhone());
        dto.setContactEmail(fp.getContactEmail());
        dto.setProfilePhotoUrl(fp.getProfilePhotoUrl());
        dto.setVerificationStatus(fp.getVerificationStatus());
        dto.setVerificationNotes(fp.getVerificationNotes());
        dto.setAvgRating(fp.getAvgRating());
        dto.setTotalReviews(fp.getTotalReviews());
        dto.setTotalSales(fp.getTotalSales());
        dto.setProductCount(productRepository.countByFarmerId(fp.getId()));
        dto.setCreatedAt(fp.getCreatedAt());
        return dto;
    }
}
