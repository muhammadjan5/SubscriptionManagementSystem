package com.mfsys.SubscriptionManagementSystem.controller;

import com.mfsys.SubscriptionManagementSystem.constants.AppConstants;
import com.mfsys.SubscriptionManagementSystem.service.SubscriptionService;
import com.mfsys.SubscriptionManagementSystem.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppConstants.Endpoints.SUBSCRIPTION_BASE)
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;


    @GetMapping("/available")
    public ResponseEntity<ApiResponse> getAvailableSubscriptions() {
        List<SubscriptionDTO> subscriptions = subscriptionService.getAllActiveSubscriptions();
        ApiResponse response = new ApiResponse(
                true,
                "Available subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getSubscriptionById(@PathVariable Long id) {
        SubscriptionDTO subscription = subscriptionService.getSubscriptionById(id);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription details retrieved successfully",
                subscription
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{subscriptionId}/features")
    public ResponseEntity<ApiResponse> getSubscriptionFeatures(@PathVariable Long subscriptionId) {
        List<FeatureDTO> features = subscriptionService.getSubscriptionFeatures(subscriptionId);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription features retrieved successfully",
                features
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/compare")
    public ResponseEntity<ApiResponse> compareSubscriptions(
            @RequestParam List<Long> ids) {
        List<SubscriptionDTO> subscriptions = subscriptionService.compareSubscriptions(ids);
        ApiResponse response = new ApiResponse(
                true,
                "Subscriptions compared successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/purchase")
    public ResponseEntity<ApiResponse> purchaseSubscription(
            @Valid @RequestBody PurchaseSubscriptionRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        UserSubscriptionDTO userSubscription = subscriptionService.purchaseSubscription(
                userId,
                request.getSubscriptionId()
        );
        ApiResponse response = new ApiResponse(
                true,
                AppConstants.SuccessMessages.SUBSCRIPTION_PURCHASED,
                userSubscription
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/my-subscriptions")
    public ResponseEntity<ApiResponse> getMySubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserSubscriptionDTO> subscriptions = subscriptionService.getUserSubscriptions(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Your subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveSubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserSubscriptionDTO> subscriptions = subscriptionService.getActiveUserSubscriptions(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Active subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expired")
    public ResponseEntity<ApiResponse> getExpiredSubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserSubscriptionDTO> subscriptions = subscriptionService.getExpiredUserSubscriptions(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Expired subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cancelled")
    public ResponseEntity<ApiResponse> getCancelledSubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserSubscriptionDTO> subscriptions = subscriptionService.getCancelledUserSubscriptions(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Cancelled subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse> getCurrentSubscription(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserSubscriptionDTO subscription = subscriptionService.getCurrentSubscription(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Current subscription retrieved successfully",
                subscription
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse> getSubscriptionStatus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SubscriptionStatusDTO status = subscriptionService.getSubscriptionStatus(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription status retrieved successfully",
                status
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{subscriptionId}/renew")
    public ResponseEntity<ApiResponse> renewSubscription(
            @PathVariable Long subscriptionId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserSubscriptionDTO renewed = subscriptionService.renewSubscription(userId, subscriptionId);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription renewed successfully",
                renewed
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upgrade")
    public ResponseEntity<ApiResponse> upgradeSubscription(
            @Valid @RequestBody UpgradeSubscriptionRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        UserSubscriptionDTO upgraded = subscriptionService.upgradeSubscription(
                userId,
                request.getNewSubscriptionId()
        );
        ApiResponse response = new ApiResponse(
                true,
                "Subscription upgraded successfully",
                upgraded
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/downgrade")
    public ResponseEntity<ApiResponse> downgradeSubscription(
            @Valid @RequestBody DowngradeSubscriptionRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        UserSubscriptionDTO downgraded = subscriptionService.downgradeSubscription(
                userId,
                request.getNewSubscriptionId()
        );
        ApiResponse response = new ApiResponse(
                true,
                "Subscription downgraded successfully",
                downgraded
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{subscriptionId}/cancel")
    public ResponseEntity<ApiResponse> cancelSubscription(
            @PathVariable Long subscriptionId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        subscriptionService.cancelSubscription(userId, subscriptionId);
        ApiResponse response = new ApiResponse(
                true,
                AppConstants.SuccessMessages.SUBSCRIPTION_CANCELLED
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{subscriptionId}/reactivate")
    public ResponseEntity<ApiResponse> reactivateSubscription(
            @PathVariable Long subscriptionId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserSubscriptionDTO reactivated = subscriptionService.reactivateSubscription(userId, subscriptionId);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription reactivated successfully",
                reactivated
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/usage")
    public ResponseEntity<ApiResponse> getSubscriptionUsage(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SubscriptionUsageDTO usage = subscriptionService.getSubscriptionUsage(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription usage retrieved successfully",
                usage
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-access")
    public ResponseEntity<ApiResponse> checkFeatureAccess(
            @RequestParam Long featureId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean hasAccess = subscriptionService.hasFeatureAccess(userId, featureId);
        ApiResponse response = new ApiResponse(
                true,
                hasAccess ? "Access granted" : "Access denied",
                hasAccess
        );
        return ResponseEntity.ok(response);
    }


    @GetMapping("/my-features")
    public ResponseEntity<ApiResponse> getMyFeatures(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FeatureDTO> features = subscriptionService.getUserFeatures(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Your available features retrieved successfully",
                features
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse> getSubscriptionHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<UserSubscriptionDTO> history = subscriptionService.getSubscriptionHistory(userId, page, size);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription history retrieved successfully",
                history
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse> getRecommendedSubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<SubscriptionDTO> recommendations = subscriptionService.getRecommendedSubscriptions(userId);
        ApiResponse response = new ApiResponse(
                true,
                "Recommended subscriptions retrieved successfully",
                recommendations
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/create")
    public ResponseEntity<ApiResponse> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request) {
        SubscriptionDTO created = subscriptionService.createSubscription(request);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription plan created successfully",
                created
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<ApiResponse> updateSubscription(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSubscriptionRequest request) {
        SubscriptionDTO updated = subscriptionService.updateSubscription(id, request);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription plan updated successfully",
                updated
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ApiResponse> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        ApiResponse response = new ApiResponse(
                true,
                "Subscription plan deleted successfully"
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse> getAllSubscriptions() {
        List<SubscriptionDTO> subscriptions = subscriptionService.getAllSubscriptions();
        ApiResponse response = new ApiResponse(
                true,
                "All subscriptions retrieved successfully",
                subscriptions
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/statistics")
    public ResponseEntity<ApiResponse> getSubscriptionStatistics() {
        SubscriptionStatisticsDTO stats = subscriptionService.getSubscriptionStatistics();
        ApiResponse response = new ApiResponse(
                true,
                "Subscription statistics retrieved successfully",
                stats
        );
        return ResponseEntity.ok(response);
    }
}