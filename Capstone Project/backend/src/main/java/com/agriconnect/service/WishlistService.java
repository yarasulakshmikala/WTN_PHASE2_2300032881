package com.agriconnect.service;

import com.agriconnect.dto.product.ProductDto;
import com.agriconnect.entity.Product;
import com.agriconnect.entity.User;
import com.agriconnect.entity.Wishlist;
import com.agriconnect.entity.WishlistItem;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.ProductMapper;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.UserRepository;
import com.agriconnect.repository.WishlistItemRepository;
import com.agriconnect.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistService(WishlistRepository wishlistRepository,
                           WishlistItemRepository wishlistItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<ProductDto> getWishlist(Long buyerId) {
        Wishlist wishlist = getOrCreateWishlist(buyerId);
        return wishlist.getItems().stream()
                .map(wi -> ProductMapper.toDto(wi.getProduct()))
                .toList();
    }

    @Transactional
    public List<ProductDto> addProduct(Long buyerId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(buyerId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (wishlistItemRepository.findByWishlistIdAndProductId(wishlist.getId(), productId).isEmpty()) {
            WishlistItem item = new WishlistItem();
            item.setWishlist(wishlist);
            item.setProduct(product);
            wishlist.getItems().add(item);
            wishlistRepository.save(wishlist);
        }
        return getWishlist(buyerId);
    }

    @Transactional
    public List<ProductDto> removeProduct(Long buyerId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(buyerId);
        wishlistItemRepository.deleteByWishlistIdAndProductId(wishlist.getId(), productId);
        wishlist.getItems().removeIf(wi -> wi.getProduct().getId().equals(productId));
        return wishlist.getItems().stream()
                .map(wi -> ProductMapper.toDto(wi.getProduct()))
                .toList();
    }

    private Wishlist getOrCreateWishlist(Long buyerId) {
        return wishlistRepository.findByBuyerId(buyerId).orElseGet(() -> {
            User buyer = userRepository.findById(buyerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Buyer not found."));
            Wishlist w = new Wishlist();
            w.setBuyer(buyer);
            return wishlistRepository.save(w);
        });
    }
}
