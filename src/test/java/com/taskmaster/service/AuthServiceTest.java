package com.taskmaster.service;

import com.taskmaster.dto.LoginRequest;
import com.taskmaster.dto.RegisterRequest;
import com.taskmaster.dto.UserSummaryResponse;
import com.taskmaster.entity.User;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import com.taskmaster.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private TaskRepository taskRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("john_doe");
        registerRequest.setEmail("john@example.com");
        registerRequest.setPassword("securePass123");
        registerRequest.setFullName("John Doe");
    }

    // ─── Registration Tests ───────────────────────────────────────────────────

    @Test
    @DisplayName("registerUser → success when username and email are unique")
    void registerUser_Success() {
        when(userRepository.existsByUsername("john_doe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("securePass123")).thenReturn("$2a$hashed");

        User savedUser = new User("john_doe", "john@example.com", "$2a$hashed", "John Doe");
        savedUser.setId(1L);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserSummaryResponse result = authService.registerUser(registerRequest);

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("john_doe");
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("registerUser → throws BadRequestException when username already taken")
    void registerUser_DuplicateUsername_ThrowsBadRequest() {
        when(userRepository.existsByUsername("john_doe")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(registerRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already taken");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerUser → throws BadRequestException when email already registered")
    void registerUser_DuplicateEmail_ThrowsBadRequest() {
        when(userRepository.existsByUsername("john_doe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerUser(registerRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerUser → password is encoded before saving")
    void registerUser_PasswordIsHashed() {
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("securePass123")).thenReturn("$2a$hashedPassword");

        User savedUser = new User("john_doe", "john@example.com", "$2a$hashedPassword", "John Doe");
        savedUser.setId(1L);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        authService.registerUser(registerRequest);

        verify(passwordEncoder).encode("securePass123");
        verify(userRepository).save(argThat(user ->
                user.getPassword().equals("$2a$hashedPassword")
        ));
    }

    // ─── Profile Update Tests ─────────────────────────────────────────────────

    @Test
    @DisplayName("updateProfile → updates only provided fields (partial update)")
    void updateProfile_PartialUpdate() {
        User user = new User("john_doe", "john@example.com", "$2a$hash", "John Doe");
        user.setId(1L);
        user.setBio("Old bio");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByAssigneeId(1L)).thenReturn(java.util.Collections.emptyList());

        com.taskmaster.dto.UpdateProfileRequest updateReq = new com.taskmaster.dto.UpdateProfileRequest();
        updateReq.setBio("New bio about me");

        var result = authService.updateProfile(1L, updateReq);

        assertThat(result.getBio()).isEqualTo("New bio about me");
        assertThat(result.getFullName()).isEqualTo("John Doe"); // unchanged
    }
}
