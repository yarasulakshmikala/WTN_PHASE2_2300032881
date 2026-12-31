package com.example.secureemployeeapi.service;

import com.example.secureemployeeapi.dto.LoginRequest;
import com.example.secureemployeeapi.dto.RegisterRequest;
import com.example.secureemployeeapi.dto.TokenResponse;
import com.example.secureemployeeapi.dto.UserResponse;
import com.example.secureemployeeapi.entity.UserAccount;
import com.example.secureemployeeapi.entity.UserRole;
import com.example.secureemployeeapi.exception.DuplicateAccountException;
import com.example.secureemployeeapi.repository.UserRepository;
import com.example.secureemployeeapi.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new DuplicateAccountException("Username '" + request.username() + "' is already in use");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateAccountException("Email '" + request.email() + "' is already in use");
        }
        UserAccount account = new UserAccount(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                UserRole.USER);
        return toResponse(userRepository.save(account));
    }

    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return new TokenResponse(
                jwtService.generateToken(authentication.getName()),
                "Bearer",
                jwtService.getExpirationSeconds());
    }

    private UserResponse toResponse(UserAccount account) {
        return new UserResponse(
                account.getId(),
                account.getUsername(),
                account.getEmail(),
                account.getRole(),
                account.getCreatedAt());
    }
}
