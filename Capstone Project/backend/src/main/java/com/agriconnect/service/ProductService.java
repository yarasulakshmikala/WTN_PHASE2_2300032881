package com.agriconnect.service;

import com.agriconnect.common.PageResponse;
import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.dto.product.ProductImageDto;
import com.agriconnect.dto.product.ProductRequest;
import com.agriconnect.entity.FarmerProfile;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.ProductCategory;
import com.agriconnect.entity.ProductImage;
import com.agriconnect.entity.enums.*;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.ProductMapper;
import com.agriconnect.repository.FarmerProfileRepository;
import com.agriconnect.repository.ProductCategoryRepository;
import com.agriconnect.repository.ProductImageRepository;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.ProductSpecifications;
import com.agriconnect.util.SlugUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final FarmerProfileRepository farmerRepository;
    private final ProductImageRepository imageRepository;
    private final FileStorageService fileStorageService;

    public ProductService(ProductRepository productRepository,
                          ProductCategoryRepository categoryRepository,
                          FarmerProfileRepository farmerRepository,
                          ProductImageRepository imageRepository,
                          FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.farmerRepository = farmerRepository;
        this.imageRepository = imageRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDto> searchPublicProducts(
            String search, Long categoryId, String categorySlug,
            BigDecimal minPrice, BigDecimal maxPrice,
            String state, String district, Long farmerId,
            Boolean available, QualityGrade qualityGrade, FarmingMethod farmingMethod,
            String sortBy, int page, int size) {
        Sort sort = resolveSort(sortBy);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);

        Specification<Product> spec = ProductSpecifications.filter(
                search, categoryId, categorySlug, minPrice, maxPrice,
                state, district, farmerId, available, qualityGrade, farmingMethod,
                ModerationStatus.ACTIVE
        );
        Page<Product> result = productRepository.findAll(spec, pageable);
        return PageResponse.from(result, ProductMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        return ProductMapper.toDto(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getRelatedProducts(Long productId, int limit) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        return productRepository.findRelatedProducts(
                        product.getCategory().getId(), productId, PageRequest.of(0, Math.min(limit, 12)))
                .stream().map(ProductMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDto> getFarmerProducts(Long userId, int page, int size) {
        FarmerProfile farmer = farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found."));
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("createdAt").descending());
        return PageResponse.from(productRepository.findByFarmerId(farmer.getId(), pageable), ProductMapper::toDto);
    }

    @Transactional
    public ProductDto create(Long userId, ProductRequest request) {
        FarmerProfile farmer = farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found."));
        ProductCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));

        Product product = new Product();
        product.setFarmer(farmer);
        product.setCategory(category);
        product.setSlug(SlugUtils.toUniqueSlug(request.getName()));
        applyRequest(product, request);
        product.setModerationStatus(ModerationStatus.ACTIVE);

        if (request.getInitialImageUrl() != null && !request.getInitialImageUrl().isBlank()) {
            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setImageUrl(request.getInitialImageUrl().trim());
            img.setAltText(product.getName());
            img.setPrimaryImage(true);
            img.setDisplayOrder(0);
            product.getImages().add(img);
        }

        return ProductMapper.toDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto update(Long userId, boolean isAdmin, Long productId, ProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, userId, isAdmin);

        ProductCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category not found."));
        product.setCategory(category);
        applyRequest(product, request);
        return ProductMapper.toDto(productRepository.save(product));
    }

    @Transactional
    public void delete(Long userId, boolean isAdmin, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, userId, isAdmin);
        product.getImages().forEach(img -> fileStorageService.deleteQuietly(img.getImageUrl()));
        productRepository.delete(product);
    }

    @Transactional
    public ProductImageDto uploadImage(Long userId, boolean isAdmin, Long productId, MultipartFile file, boolean makePrimary) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, userId, isAdmin);

        if (product.getImages().size() >= 8) {
            throw new BadRequestException("A product can have at most 8 images.");
        }

        String url = fileStorageService.storeImage(file, "products");
        boolean primary = makePrimary || product.getImages().isEmpty();
        if (primary) {
            product.getImages().forEach(img -> img.setPrimaryImage(false));
        }

        ProductImage img = new ProductImage();
        img.setProduct(product);
        img.setImageUrl(url);
        img.setAltText(product.getName());
        img.setPrimaryImage(primary);
        img.setDisplayOrder(product.getImages().size());
        product.getImages().add(img);
        productRepository.save(product);
        return ProductMapper.toImageDto(img);
    }

    @Transactional
    public void deleteImage(Long userId, boolean isAdmin, Long productId, Long imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, userId, isAdmin);

        ProductImage target = imageRepository.findById(imageId)
                .filter(img -> img.getProduct().getId().equals(productId))
                .orElseThrow(() -> new ResourceNotFoundException("Product image not found."));

        boolean wasPrimary = target.isPrimaryImage();
        fileStorageService.deleteQuietly(target.getImageUrl());
        product.getImages().remove(target);
        if (wasPrimary && !product.getImages().isEmpty()) {
            product.getImages().get(0).setPrimaryImage(true);
        }
        productRepository.save(product);
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription().trim());
        product.setCropVariety(request.getCropVariety());
        product.setQuantityAvailable(request.getQuantityAvailable());
        product.setUnit(request.getUnit());
        product.setPricePerUnit(request.getPricePerUnit());
        product.setMinOrderQuantity(request.getMinOrderQuantity());
        product.setHarvestDate(request.getHarvestDate());
        product.setQualityGrade(request.getQualityGrade());
        product.setFarmingMethod(request.getFarmingMethod());
        product.setState(request.getState().trim());
        product.setDistrict(request.getDistrict().trim());
        product.setVillage(request.getVillage());
        product.setAvailable(request.isAvailable() && request.getQuantityAvailable().compareTo(BigDecimal.ZERO) > 0);
    }

    private void verifyOwnership(Product product, Long userId, boolean isAdmin) {
        if (!isAdmin && !product.getFarmer().getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only manage your own agricultural product listings.");
        }
    }

    private Sort resolveSort(String sortBy) {
        if (sortBy == null) return Sort.by(Sort.Direction.DESC, "createdAt");
        return switch (sortBy.toLowerCase()) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "pricePerUnit");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "pricePerUnit");
            case "rating" -> Sort.by(Sort.Direction.DESC, "avgRating");
            case "popular" -> Sort.by(Sort.Direction.DESC, "totalSold");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}
