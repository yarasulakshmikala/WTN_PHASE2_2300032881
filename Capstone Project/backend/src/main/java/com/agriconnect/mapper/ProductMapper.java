package com.agriconnect.mapper;

import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.dto.product.ProductImageDto;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.ProductImage;
import java.util.List;

public final class ProductMapper {
    private ProductMapper() {}

    public static ProductDto toDto(Product p) {
        ProductDto dto = new ProductDto();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setSlug(p.getSlug());
        dto.setDescription(p.getDescription());
        dto.setCropVariety(p.getCropVariety());
        dto.setCategoryId(p.getCategory().getId());
        dto.setCategoryName(p.getCategory().getName());
        dto.setCategorySlug(p.getCategory().getSlug());
        dto.setFarmerId(p.getFarmer().getId());
        dto.setFarmerName(p.getFarmer().getUser().getFullName());
        dto.setFarmName(p.getFarmer().getFarmName());
        dto.setFarmerVerificationStatus(p.getFarmer().getVerificationStatus());
        dto.setQuantityAvailable(p.getQuantityAvailable());
        dto.setUnit(p.getUnit());
        dto.setPricePerUnit(p.getPricePerUnit());
        dto.setMinOrderQuantity(p.getMinOrderQuantity());
        dto.setHarvestDate(p.getHarvestDate());
        dto.setQualityGrade(p.getQualityGrade());
        dto.setFarmingMethod(p.getFarmingMethod());
        dto.setState(p.getState());
        dto.setDistrict(p.getDistrict());
        dto.setVillage(p.getVillage());
        dto.setAvailable(p.isAvailable());
        dto.setModerationStatus(p.getModerationStatus());
        dto.setModerationNotes(p.getModerationNotes());
        dto.setAvgRating(p.getAvgRating());
        dto.setTotalReviews(p.getTotalReviews());
        dto.setTotalSold(p.getTotalSold());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());

        List<ProductImageDto> imageDtos = p.getImages().stream().map(ProductMapper::toImageDto).toList();
        dto.setImages(imageDtos);
        dto.setPrimaryImageUrl(imageDtos.stream()
                .filter(ProductImageDto::isPrimaryImage)
                .map(ProductImageDto::getImageUrl)
                .findFirst()
                .orElse(imageDtos.isEmpty() ? null : imageDtos.get(0).getImageUrl()));
        return dto;
    }

    public static ProductImageDto toImageDto(ProductImage img) {
        ProductImageDto dto = new ProductImageDto();
        dto.setId(img.getId());
        dto.setImageUrl(img.getImageUrl());
        dto.setAltText(img.getAltText());
        dto.setPrimaryImage(img.isPrimaryImage());
        dto.setDisplayOrder(img.getDisplayOrder());
        return dto;
    }
}
