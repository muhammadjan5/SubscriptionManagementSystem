package com.mfsys.SubscriptionManagementSystem.service;
import com.mfsys.SubscriptionManagementSystem.constants.AppConstants;
import com.mfsys.SubscriptionManagementSystem.entity.User;
import com.mfsys.SubscriptionManagementSystem.entity.UserSubscription;
import com.mfsys.SubscriptionManagementSystem.repository.UserRepository;
import com.mfsys.SubscriptionManagementSystem.repository.UserSubscriptionRepository;
import com.mfsys.SubscriptionManagementSystem.dto.*;
import com.mfsys.SubscriptionManagementSystem.exception.DuplicateResourceException;
import com.mfsys.SubscriptionManagementSystem.exception.ResourceNotFoundException;
import com.mfsys.SubscriptionManagementSystem.exception.UserDisabledException;
import com.mfsys.SubscriptionManagementSystem.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Check for duplicate username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(AppConstants.ErrorMessages.DUPLICATE_USERNAME);
        }

        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(AppConstants.ErrorMessages.DUPLICATE_EMAIL);
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getEnabled(),
                savedUser.getCreatedAt()
        );
    }

    public LoginResponse login(LoginRequest request) {
        // Find user by username
        User user = (User) userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException(
                        AppConstants.ErrorMessages.INVALID_CREDENTIALS));

        // Check if user is enabled
        if (!user.getEnabled()) {
            throw new UserDisabledException(AppConstants.ErrorMessages.USER_DISABLED);
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException(AppConstants.ErrorMessages.INVALID_CREDENTIALS);
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getEmail());

        // Get active subscription if exists
        UserSubscriptionDTO activeSubscription = getActiveSubscription(user.getId());

        return new LoginResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                AppConstants.SuccessMessages.LOGIN_SUCCESS,
                activeSubscription
        );
    }

    public UserResponse getUserProfile(Long userId) {
        User user = (User) userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.USER_NOT_FOUND));

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }

    private UserSubscriptionDTO getActiveSubscription(Long userId) {
        List<UserSubscription> activeSubscriptions = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        if (activeSubscriptions.isEmpty()) {
            return null;
        }

        UserSubscription latest = activeSubscriptions.getFirst();
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), latest.getEndDate());

        return new UserSubscriptionDTO(
                latest.getId(),
                latest.getUser().getId(),
                latest.getSubscription().getId(),
                latest.getSubscription().getName(),
                latest.getStartDate(),
                latest.getEndDate(),
                latest.getStatus(),
                (int) Math.max(0, daysRemaining)
        );
    }
}