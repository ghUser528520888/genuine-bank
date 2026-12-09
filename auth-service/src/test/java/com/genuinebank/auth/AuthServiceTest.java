package com.genuinebank.auth;

import com.genuinebank.auth.dto.RegisterRequest;
import com.genuinebank.auth.entity.User;
import com.genuinebank.auth.repository.UserRepository;
import com.genuinebank.auth.service.AuthService;
import com.genuinebank.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerAndAuthenticate_shouldSucceed() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setRole("CUSTOMER");

        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(
                User.builder().id(java.util.UUID.randomUUID()).username("testuser")
                        .passwordHash("hashed-password").role("CUSTOMER")
                        .createdAt(Instant.now()).build()
        ));
        when(passwordEncoder.matches("password123", "hashed-password")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "CUSTOMER")).thenReturn("fake-jwt-token");

        authService.register(request);

        verify(userRepository, times(1)).save(any(User.class));

        String token = authService.authenticate("testuser", "password123");
        assertEquals("fake-jwt-token", token);

        assertThrows(IllegalArgumentException.class, () -> authService.authenticate("testuser", "wrongpassword"));
    }

    @Test
    void registerDuplicateUsername_shouldThrow() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("dupuser");
        request.setPassword("password123");
        request.setRole("CUSTOMER");

        when(userRepository.existsByUsername("dupuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.register(request);

        when(userRepository.existsByUsername("dupuser")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void authenticate_userNotFound_shouldThrow() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate("nonexistent", "password123"));
    }

    @Test
    void authenticate_wrongPassword_shouldThrow() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(
                User.builder().id(java.util.UUID.randomUUID()).username("testuser")
                        .passwordHash("hashed-password").role("CUSTOMER")
                        .createdAt(Instant.now()).build()
        ));
        when(passwordEncoder.matches("wrongpassword", "hashed-password")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate("testuser", "wrongpassword"));
    }
}