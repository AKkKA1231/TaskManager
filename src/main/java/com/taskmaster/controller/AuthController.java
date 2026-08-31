package com.taskmaster.controller;

import com.taskmaster.dto.*;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController exposes all authentication and user profile endpoints.
 *
 * Public endpoints (no JWT required):
 *   POST /api/v1/auth/register  — create a new account
 *   POST /api/v1/auth/login     — obtain a JWT token
 *
 * Protected endpoints (require Bearer JWT):
 *   GET  /api/v1/auth/me        — get current user profile
 *   PUT  /api/v1/auth/profile   — update profile fields
 *   POST /api/v1/auth/logout    — stateless logout confirmation
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "User registration, login, and profile management")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user account.
     * Validates username/email uniqueness, hashes the password, and persists the user.
     *
     * @param request registration payload (username, email, password, fullName)
     * @return 201 Created with the new user summary
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserSummaryResponse userSummary = authService.registerUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", userSummary));
    }

    /**
     * Authenticates credentials and returns a JWT Bearer token.
     *
     * @param request login payload (usernameOrEmail, password)
     * @return 200 OK with JWT token and user info
     */
    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.loginUser(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    /**
     * Returns the full profile of the currently authenticated user,
     * including task statistics.
     *
     * @param currentUser injected from JWT via Spring Security context
     * @return 200 OK with full user profile
     */
    @GetMapping("/me")
    @Operation(summary = "Get current user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        UserProfileResponse profile = authService.getCurrentUserProfile(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", profile));
    }

    /**
     * Updates mutable profile fields — fullName, bio, avatarUrl.
     * Only provided (non-null) fields are updated.
     *
     * @param currentUser injected authenticated user
     * @param request     fields to update
     * @return 200 OK with updated profile
     */
    @PutMapping("/profile")
    @Operation(summary = "Update user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody UpdateProfileRequest request) {

        UserProfileResponse updated = authService.updateProfile(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    /**
     * Stateless logout — JWT tokens are self-contained; logout is handled client-side
     * by discarding the token. This endpoint confirms the logout action.
     *
     * @return 200 OK with logout confirmation message
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout (invalidate client-side JWT)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully. Please discard your token."));
    }
}
