package com.agriconnect.service;

import com.agriconnect.config.AppProperties;
import com.agriconnect.dto.cart.CartDto;
import com.agriconnect.dto.cart.CartItemRequest;
import com.agriconnect.dto.cart.UpdateCartItemRequest;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.ModerationStatus;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.repository.CartItemRepository;
import com.agriconnect.repository.CartRepository;
import com.agriconnect.repository.ProductRepository;
import com.agriconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AppProperties appProperties;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository,
                       AppProperties appProperties) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.appProperties = appProperties;
    }

    @Transactional
    public CartDto getCart(Long buyerId) {
        Cart cart = getOrCreateCart(buyerId);
        return toDto(cart);
    }

    @Transactional
    public CartDto addItem(Long buyerId, CartItemRequest request) {
        Cart cart = getOrCreateCart(buyerId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (!product.isAvailable() || product.getModerationStatus() != ModerationStatus.ACTIVE) {
            throw new BadRequestException("This product is currently unavailable for purchase.");
        }

        Optional<CartItem> existingOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());
        BigDecimal desiredQty = existingOpt
                .map(item -> item.getQuantity().add(request.getQuantity()))
                .orElse(request.getQuantity());

        validateQuantity(product, desiredQty);

        if (existingOpt.isPresent()) {
            CartItem item = existingOpt.get();
            item.setQuantity(desiredQty);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(desiredQty);
            cart.getItems().add(item);
            cartRepository.save(cart);
        }

        return toDto(getOrCreateCart(buyerId));
    }

    @Transactional
    public CartDto updateItem(Long buyerId, Long itemId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart(buyerId);
        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));

        validateQuantity(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return toDto(getOrCreateCart(buyerId));
    }

    @Transactional
    public CartDto removeItem(Long buyerId, Long itemId) {
        Cart cart = getOrCreateCart(buyerId);
        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return toDto(getOrCreateCart(buyerId));
    }

    @Transactional
    public CartDto clearCart(Long buyerId) {
        Cart cart = getOrCreateCart(buyerId);
        cart.getItems().clear();
        cartRepository.save(cart);
        return toDto(cart);
    }

    public Cart getOrCreateCart(Long buyerId) {
        return cartRepository.findByBuyerId(buyerId).orElseGet(() -> {
            User buyer = userRepository.findById(buyerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Buyer not found."));
            Cart c = new Cart();
            c.setBuyer(buyer);
            return cartRepository.save(c);
        });
    }

    public void validateQuantity(Product product, BigDecimal quantity) {
        if (!product.isAvailable() || product.getModerationStatus() != ModerationStatus.ACTIVE) {
            throw new BadRequestException("'" + product.getName() + "' is no longer available.");
        }
        if (quantity.compareTo(product.getMinOrderQuantity()) < 0) {
            throw new BadRequestException("Minimum order quantity for '" + product.getName()
                    + "' is " + product.getMinOrderQuantity() + " " + product.getUnit() + ".");
        }
        if (quantity.compareTo(product.getQuantityAvailable()) > 0) {
            throw new BadRequestException("Only " + product.getQuantityAvailable() + " "
                    + product.getUnit() + " available for '" + product.getName() + "'.");
        }
    }

    public BigDecimal calculateDeliveryChargeForSeller(BigDecimal sellerSubtotal) {
        BigDecimal threshold = appProperties.getOrder().getFreeDeliveryThresholdPerSeller();
        if (sellerSubtotal.compareTo(threshold) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return appProperties.getOrder().getDeliveryChargePerSeller().setScale(2, RoundingMode.HALF_UP);
    }

    private CartDto toDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());

        List<CartDto.CartItemDto> itemDtos = new ArrayList<>();
        Map<Long, BigDecimal> sellerSubtotals = new LinkedHashMap<>();
        BigDecimal grandSubtotal = BigDecimal.ZERO;

        for (CartItem ci : cart.getItems()) {
            Product p = ci.getProduct();
            BigDecimal lineTotal = p.getPricePerUnit().multiply(ci.getQuantity()).setScale(2, RoundingMode.HALF_UP);
            grandSubtotal = grandSubtotal.add(lineTotal);
            sellerSubtotals.merge(p.getFarmer().getId(), lineTotal, BigDecimal::add);

            CartDto.CartItemDto idto = new CartDto.CartItemDto();
            idto.setId(ci.getId());
            idto.setProductId(p.getId());
            idto.setProductName(p.getName());
            idto.setPrimaryImageUrl(p.getImages().stream()
                    .filter(ProductImage::isPrimaryImage)
                    .map(ProductImage::getImageUrl)
                    .findFirst()
                    .orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getImageUrl()));
            idto.setFarmerId(p.getFarmer().getId());
            idto.setFarmName(p.getFarmer().getFarmName());
            idto.setUnit(p.getUnit());
            idto.setUnitPrice(p.getPricePerUnit());
            idto.setQuantity(ci.getQuantity());
            idto.setMinOrderQuantity(p.getMinOrderQuantity());
            idto.setAvailableStock(p.getQuantityAvailable());
            idto.setAvailable(p.isAvailable() && p.getModerationStatus() == ModerationStatus.ACTIVE
                    && p.getQuantityAvailable().compareTo(ci.getQuantity()) >= 0);
            idto.setLineTotal(lineTotal);
            itemDtos.add(idto);
        }

        BigDecimal delivery = BigDecimal.ZERO;
        for (BigDecimal sSub : sellerSubtotals.values()) {
            delivery = delivery.add(calculateDeliveryChargeForSeller(sSub));
        }

        dto.setItems(itemDtos);
        dto.setTotalItemCount(itemDtos.size());
        dto.setSellerCount(sellerSubtotals.size());
        dto.setSubtotal(grandSubtotal.setScale(2, RoundingMode.HALF_UP));
        dto.setEstimatedDeliveryCharge(delivery.setScale(2, RoundingMode.HALF_UP));
        dto.setEstimatedTotal(grandSubtotal.add(delivery).setScale(2, RoundingMode.HALF_UP));
        return dto;
    }
}
