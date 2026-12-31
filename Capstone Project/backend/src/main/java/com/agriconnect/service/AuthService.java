package com.agriconnect.service;

import com.agriconnect.config.AppProperties;
import com.agriconnect.dto.auth.*;
import com.agriconnect.entity.*;
import com.agriconnect.entity.enums.BuyerType;
import com.agriconnect.entity.enums.NotificationType;
import com.agriconnect.entity.enums.Role;
import com.agriconnect.entity.enums.VerificationStatus;
import com.agriconnect.exception.BadRequestException;
import com.agriconnect.exception.ConflictException;
import com.agriconnect.exception.ForbiddenException;
import com.agriconnect.exception.ResourceNotFoundException;
import com.agriconnect.mapper.UserMapper;
import com.agriconnect.repository.*;
import com.agriconnect.security.CustomUserDetails;
import com.agriconnect.security.JwtService;
import com.agriconnect.util.TokenHashUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final BuyerProfileRepository buyerProfileRepository;
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppProperties appProperties;
    private final NotificationService notificationService;

    public AuthService(UserRepository userRepository,
                       FarmerProfileRepository farmerProfileRepository,
                       BuyerProfileRepository buyerProfileRepository,
                       CartRepository cartRepository,
                       WishlistRepository wishlistRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       AppProperties appProperties,
                       NotificationService notificationService) {
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.buyerProfileRepository = buyerProfileRepository;
        this.cartRepository = cartRepository;
        this.wishlistRepository = wishlistRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
        this.notificationService = notificationService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == Role.ADMIN) {
            throw new ForbiddenException("Self-registration as ADMIN is not permitted.");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String normalizedPhone = request.getPhone().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new ConflictException("An account with this phone number already exists.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(normalizedPhone);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);
        user.setEmailVerified(false);
        user = userRepository.save(user);

        FarmerProfile farmerProfile = null;
        BuyerProfile buyerProfile = null;

        if (request.getRole() == Role.FARMER) {
            if (isBlank(request.getFarmName()) || isBlank(request.getState())
                    || isBlank(request.getDistrict()) || isBlank(request.getVillage())) {
                throw new BadRequestException("Farm name, state, district, and village are required for farmer registration.");
            }
            farmerProfile = new FarmerProfile();
            farmerProfile.setUser(user);
            farmerProfile.setFarmName(request.getFarmName().trim());
            farmerProfile.setState(request.getState().trim());
            farmerProfile.setDistrict(request.getDistrict().trim());
            farmerProfile.setVillage(request.getVillage().trim());
            farmerProfile.setAddressLine(request.getAddressLine());
            farmerProfile.setPincode(request.getPincode());
            farmerProfile.setDescription(request.getFarmDescription());
            farmerProfile.setContactPhone(normalizedPhone);
            farmerProfile.setContactEmail(normalizedEmail);
            farmerProfile.setVerificationStatus(VerificationStatus.PENDING);
            farmerProfile = farmerProfileRepository.save(farmerProfile);

            notificationService.create(
                    user,
                    NotificationType.FARMER_VERIFICATION,
                    "Welcome to AgriConnect!",
                    "Your farm profile '" + farmerProfile.getFarmName()
                            + "' has been created and is pending admin verification.",
                    "FARMER",
                    farmerProfile.getId()
            );
        } else {
            buyerProfile = new BuyerProfile();
            buyerProfile.setUser(user);
            buyerProfile.setBuyerType(request.getBuyerType() == null ? BuyerType.CONSUMER : request.getBuyerType());
            buyerProfile.setBusinessName(request.getBusinessName());
            buyerProfile.setGstNumber(request.getGstNumber());
            buyerProfile = buyerProfileRepository.save(buyerProfile);

            Cart cart = new Cart();
            cart.setBuyer(user);
            cartRepository.save(cart);

            Wishlist wishlist = new Wishlist();
            wishlist.setBuyer(user);
            wishlistRepository.save(wishlist);

            notificationService.create(
                    user,
                    NotificationType.SYSTEM,
                    "Welcome to AgriConnect!",
                    "Your buyer account is active. Browse fresh produce directly from verified farmers.",
                    "USER",
                    user.getId()
            );
        }

        CustomUserDetails principal = new CustomUserDetails(user);
        String token = jwtService.generateToken(principal);
        UserSummaryDto summary = UserMapper.toSummary(user, farmerProfile, buyerProfile);
        return new AuthResponse(token, jwtService.getExpirationMs(), summary);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        if (!user.isActive()) {
            throw new ForbiddenException("Your account has been deactivated. Please contact support.");
        }

        String token = jwtService.generateToken(principal);
        UserSummaryDto summary = buildUserSummary(user);
        return new AuthResponse(token, jwtService.getExpirationMs(), summary);
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUserSummary(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return buildUserSummary(user);
    }

    @Transactional
    public Map<String, String> forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        var userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String rawToken = TokenHashUtils.generateRawToken();
            String tokenHash = TokenHashUtils.sha256Hex(rawToken);

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUser(user);
            resetToken.setTokenHash(tokenHash);
            resetToken.setExpiresAt(Instant.now().plus(appProperties.getResetPassword().getTokenExpiryMinutes(), ChronoUnit.MINUTES));
            resetToken.setUsed(false);
            resetTokenRepository.save(resetToken);

            String resetLink = appProperties.getResetPassword().getFrontendBaseUrl()
                    + "/reset-password?token=" + rawToken;
            log.info("[DEMO PASSWORD RESET] Email: {} | Link: {}", user.getEmail(), resetLink);

            // Returned only for local demo usability when no SMTP server is configured
            return Map.of(
                    "message", "If an account exists for that email, a password reset link has been generated.",
                    "demoResetToken", rawToken,
                    "note", "Demo mode: SMTP is not configured, so the reset token is returned here and logged server-side."
            );
        }

        return Map.of(
                "message", "If an account exists for that email, a password reset link has been generated."
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String tokenHash = TokenHashUtils.sha256Hex(request.getToken().trim());
        PasswordResetToken resetToken = resetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("This password reset token has expired or has already been used.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        notificationService.create(
                user,
                NotificationType.SYSTEM,
                "Password Updated",
                "Your account password was successfully reset.",
                "USER",
                user.getId()
        );
    }

    public UserSummaryDto buildUserSummary(User user) {
        FarmerProfile farmer = farmerProfileRepository.findByUserId(user.getId()).orElse(null);
        BuyerProfile buyer = buyerProfileRepository.findByUserId(user.getId()).orElse(null);
        return UserMapper.toSummary(user, farmer, buyer);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
