package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.market.MarketPriceDto;
import com.agriconnect.dto.market.MarketPriceRequest;
import com.agriconnect.entity.MarketPrice;
import com.agriconnect.entity.ProductCategory;
import com.agriconnect.entity.User;
import com.agriconnect.entity.enums.MarketDataSource;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.MarketPriceRepository;
import com.agriconnect.repository.ProductCategoryRepository;
import com.agriconnect.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class MarketPriceService {

    private final MarketPriceRepository marketPriceRepository;
    private final ProductCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public MarketPriceService(MarketPriceRepository marketPriceRepository,
                              ProductCategoryRepository categoryRepository,
                              UserRepository userRepository) {
        this.marketPriceRepository = marketPriceRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<MarketPriceDto> search(String crop, String state, String district, Long categoryId, int page, int size) {
        Page<MarketPrice> result = marketPriceRepository.searchPrices(
                clean(crop), clean(state), clean(district), categoryId,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100)));
        return PageResponse.from(result, this::toDto);
    }

    @Transactional(readOnly = true)
    public List<MarketPriceDto> getTrends(String cropName) {
        return marketPriceRepository.findByCropNameIgnoreCaseOrderByPriceDateAsc(cropName.trim())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, List<String>> getMetadata() {
        return Map.of(
                "crops", marketPriceRepository.findDistinctCropNames(),
                "states", marketPriceRepository.findDistinctStates()
        );
    }

    @Transactional
    public MarketPriceDto create(Long adminId, MarketPriceRequest request) {
        validateRange(request);
        MarketPrice mp = new MarketPrice();
        User admin = userRepository.findById(adminId).orElse(null);
        mp.setCreatedBy(admin);
        apply(mp, request);
        mp.setDataSource(request.isSampleData() ? MarketDataSource.SAMPLE_DEMO : MarketDataSource.ADMIN_ENTRY);
        return toDto(marketPriceRepository.save(mp));
    }

    @Transactional
    public MarketPriceDto update(Long id, MarketPriceRequest request) {
        validateRange(request);
        MarketPrice mp = marketPriceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Market price record not found."));
        apply(mp, request);
        mp.setDataSource(request.isSampleData() ? MarketDataSource.SAMPLE_DEMO : MarketDataSource.ADMIN_ENTRY);
        return toDto(marketPriceRepository.save(mp));
    }

    @Transactional
    public void delete(Long id) {
        MarketPrice mp = marketPriceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Market price record not found."));
        marketPriceRepository.delete(mp);
    }

    private void apply(MarketPrice mp, MarketPriceRequest r) {
        mp.setCropName(r.getCropName().trim());
        if (r.getCategoryId() != null) {
            ProductCategory cat = categoryRepository.findById(r.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
            mp.setCategory(cat);
        } else {
            mp.setCategory(null);
        }
        mp.setMarketName(r.getMarketName().trim());
        mp.setDistrict(r.getDistrict().trim());
        mp.setState(r.getState().trim());
        mp.setMinPrice(r.getMinPrice());
        mp.setMaxPrice(r.getMaxPrice());
        mp.setAvgPrice(r.getAvgPrice());
        mp.setUnit(r.getUnit().trim().toUpperCase());
        mp.setPriceDate(r.getPriceDate());
        mp.setSampleData(r.isSampleData());
    }

    private void validateRange(MarketPriceRequest r) {
        if (r.getMaxPrice().compareTo(r.getMinPrice()) < 0) {
            throw new BadRequestException("Maximum price cannot be less than minimum price.");
        }
        if (r.getAvgPrice().compareTo(r.getMinPrice()) < 0 || r.getAvgPrice().compareTo(r.getMaxPrice()) > 0) {
            throw new BadRequestException("Average price must be between minimum and maximum price.");
        }
    }

    private String clean(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private MarketPriceDto toDto(MarketPrice mp) {
        MarketPriceDto dto = new MarketPriceDto();
        dto.setId(mp.getId());
        dto.setCropName(mp.getCropName());
        if (mp.getCategory() != null) {
            dto.setCategoryId(mp.getCategory().getId());
            dto.setCategoryName(mp.getCategory().getName());
        }
        dto.setMarketName(mp.getMarketName());
        dto.setDistrict(mp.getDistrict());
        dto.setState(mp.getState());
        dto.setMinPrice(mp.getMinPrice());
        dto.setMaxPrice(mp.getMaxPrice());
        dto.setAvgPrice(mp.getAvgPrice());
        dto.setUnit(mp.getUnit());
        dto.setPriceDate(mp.getPriceDate());
        dto.setDataSource(mp.getDataSource());
        dto.setSampleData(mp.isSampleData());
        return dto;
    }
}
