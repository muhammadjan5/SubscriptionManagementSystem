package com.mfsys.SubscriptionManagementSystem.controller;
import com.mfsys.SubscriptionManagementSystem.constants.AppConstants;
import com.mfsys.SubscriptionManagementSystem.service.AuthService;
import com.mfsys.SubscriptionManagementSystem.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.Endpoints.AUTH_BASE)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(AppConstants.Endpoints.REGISTER)
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest request) {
        UserResponse userResponse = authService.register(request);
        ApiResponse response = new ApiResponse(
                true,
                AppConstants.SuccessMessages.REGISTRATION_SUCCESS,
                userResponse
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping(AppConstants.Endpoints.LOGIN)
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        LoginResponse loginResponse = authService.login(request);
        ApiResponse response = new ApiResponse(true, loginResponse.getMessage(), loginResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserResponse userResponse = authService.getUserProfile(userId);
        ApiResponse response = new ApiResponse(true, "Profile retrieved successfully", userResponse);
        return ResponseEntity.ok(response);
    }
}