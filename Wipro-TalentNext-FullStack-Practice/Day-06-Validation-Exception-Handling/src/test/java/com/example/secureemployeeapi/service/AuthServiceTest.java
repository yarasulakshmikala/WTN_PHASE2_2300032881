package com.example.secureemployeeapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.secureemployeeapi.dto.LoginRequest;
import com.example.secureemployeeapi.dto.RegisterRequest;
import com.example.secureemployeeapi.dto.TokenResponse;
import com.example.secureemployeeapi.entity.UserAccount;
import com.example.secureemployeeapi.entity.UserRole;
import com.example.secureemployeeapi.exception.DuplicateAccountException;
import com.example.secureemployeeapi.repository.UserRepository;
import com.example.secureemployeeapi.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    void registersUserWithHashedPasswordAndDefaultRole() {
        when(userRepository.existsByUsernameIgnoreCase("asha")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("UserPass123!")).thenReturn("$2a$test-hash");
        when(userRepository.save(any(UserAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = authService.register(new RegisterRequest("asha", "asha@example.com", "UserPass123!"));

        assertEquals("asha", result.username());
        assertEquals(UserRole.USER, result.role());
        verify(passwordEncoder).encode("UserPass123!");
        verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(
                account -> account.getPasswordHash().equals("$2a$test-hash")
                        && account.getRole() == UserRole.USER));
    }

    @Test
    void rejectsDuplicateUsername() {
        when(userRepository.existsByUsernameIgnoreCase("asha")).thenReturn(true);

        assertThrows(DuplicateAccountException.class,
                () -> authService.register(new RegisterRequest("asha", "asha@example.com", "UserPass123!")));

        verify(userRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(userRepository.existsByUsernameIgnoreCase("asha")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateAccountException.class,
                () -> authService.register(new RegisterRequest("asha", "asha@example.com", "UserPass123!")));

        verify(userRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void successfulLoginReturnsSignedBearerTokenAndExpiration() {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "asha", null, List.of());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtService.generateToken("asha")).thenReturn("signed.jwt.token");
        when(jwtService.getExpirationSeconds()).thenReturn(900L);

        TokenResponse response = authService.login(new LoginRequest("asha", "UserPass123!"));

        assertEquals("signed.jwt.token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresInSeconds());
    }

    @Test
    void invalidLoginIsRejectedByAuthenticationManager() {
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("asha", "wrong-password")));

        verify(jwtService, never()).generateToken(any(String.class));
    }
}
