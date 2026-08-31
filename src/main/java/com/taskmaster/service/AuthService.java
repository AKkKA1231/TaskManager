package com.taskmaster.service;

import com.taskmaster.dto.*;
import com.taskmaster.entity.Role;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.TaskStatus;
import com.taskmaster.entity.User;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import com.taskmaster.security.JwtTokenProvider;
import com.taskmaster.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AuthService handles all user authentication and profile management operations.
 * - User registration with duplicate validation and BCrypt password encoding
 * - Login with JWT token generation
 * - Profile retrieval with task statistics
 * - Profile update (fullName, bio, avatarUrl)
 */
@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       TaskRepository taskRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Registers a new user account.
     * Validates username & email uniqueness before persisting.
     *
     * @param request registration payload
     * @return summary of the created user
     */
    public UserSummaryResponse registerUser(RegisterRequest request) {
        // Validate uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered");
        }

        // Create and persist user
        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName()
        );
        user.setRole(Role.ROLE_USER);

        User savedUser = userRepository.save(user);
        return new UserSummaryResponse(savedUser);
    }

    /**
     * Authenticates user credentials and issues a JWT access token.
     *
     * @param request login credentials
     * @return JWT token + user summary
     */
    public AuthResponse loginUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userPrincipal.getId()));

        return new AuthResponse(jwt, new UserSummaryResponse(user));
    }

    /**
     * Retrieves the full profile of the currently authenticated user,
     * including task statistics (total assigned & completed).
     *
     * @param userId authenticated user ID from JWT
     * @return full user profile
     */
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        List<Task> assignedTasks = taskRepository.findByAssigneeId(userId);
        long totalAssigned = assignedTasks.size();
        long completed = assignedTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();

        return new UserProfileResponse(user, totalAssigned, completed);
    }

    /**
     * Updates mutable profile fields for the authenticated user.
     * Only non-null fields in the request are applied.
     *
     * @param userId  authenticated user ID
     * @param request fields to update
     * @return updated user profile
     */
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        User updated = userRepository.save(user);

        List<Task> assignedTasks = taskRepository.findByAssigneeId(userId);
        long totalAssigned = assignedTasks.size();
        long completed = assignedTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                .count();

        return new UserProfileResponse(updated, totalAssigned, completed);
    }
}
