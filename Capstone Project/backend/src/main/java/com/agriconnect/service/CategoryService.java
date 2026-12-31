package com.agriconnect.service;

import com.agriconnect.dto.category.CategoryDto;
import com.agriconnect.dto.category.CategoryRequest;
import com.agriconnect.entity.ProductCategory;
import com.agriconnect.exception.ConflictException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.ProductCategoryRepository;
import com.agriconnect.util.SlugUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final ProductCategoryRepository categoryRepository;

    public CategoryService(ProductCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc()
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public CategoryDto create(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists.");
        }
        ProductCategory pc = new ProductCategory();
        pc.setName(name);
        pc.setSlug(SlugUtils.toSlug(name));
        pc.setDescription(request.getDescription());
        pc.setIconName(request.getIconName());
        pc.setActive(request.isActive());
        pc.setDisplayOrder(request.getDisplayOrder());
        return toDto(categoryRepository.save(pc));
    }

    @Transactional
    public CategoryDto update(Long id, CategoryRequest request) {
        ProductCategory pc = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        String name = request.getName().trim();
        if (!name.equalsIgnoreCase(pc.getName()) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists.");
        }
        pc.setName(name);
        pc.setSlug(SlugUtils.toSlug(name));
        pc.setDescription(request.getDescription());
        pc.setIconName(request.getIconName());
        pc.setActive(request.isActive());
        pc.setDisplayOrder(request.getDisplayOrder());
        return toDto(categoryRepository.save(pc));
    }

    @Transactional
    public void delete(Long id) {
        ProductCategory pc = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        categoryRepository.delete(pc);
    }

    public CategoryDto toDto(ProductCategory pc) {
        CategoryDto dto = new CategoryDto();
        dto.setId(pc.getId());
        dto.setName(pc.getName());
        dto.setSlug(pc.getSlug());
        dto.setDescription(pc.getDescription());
        dto.setIconName(pc.getIconName());
        dto.setActive(pc.isActive());
        dto.setDisplayOrder(pc.getDisplayOrder());
        return dto;
    }
}
