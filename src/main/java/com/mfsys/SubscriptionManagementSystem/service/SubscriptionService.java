package com.mfsys.SubscriptionManagementSystem.service;

import com.mfsys.SubscriptionManagementSystem.constants.AppConstants;
import com.mfsys.SubscriptionManagementSystem.dto.*;
import com.mfsys.SubscriptionManagementSystem.entity.*;
import com.mfsys.SubscriptionManagementSystem.exception.*;
import com.mfsys.SubscriptionManagementSystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final UserRepository userRepository;
    private final SubscriptionFeatureRepository subscriptionFeatureRepository;
    private final FeatureRepository featureRepository;

    public List<SubscriptionDTO> getAllActiveSubscriptions() {
        return subscriptionRepository.findByActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SubscriptionDTO getSubscriptionById(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.SUBSCRIPTION_NOT_FOUND));
        return convertToDTO(subscription);
    }

    public List<SubscriptionDTO> compareSubscriptions(List<Long> ids) {
        return subscriptionRepository.findAllById(ids)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserSubscriptionDTO purchaseSubscription(Long userId, Long subscriptionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.USER_NOT_FOUND));

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.SUBSCRIPTION_NOT_FOUND));

        UserSubscription userSubscription = new UserSubscription();
        userSubscription.setUser(user);
        userSubscription.setSubscription(subscription);
        userSubscription.setStartDate(LocalDateTime.now());
        userSubscription.setEndDate(LocalDateTime.now().plusDays(subscription.getValidityDays()));
        userSubscription.setStatus(AppConstants.SubscriptionStatus.ACTIVE);

        UserSubscription saved = userSubscriptionRepository.save(userSubscription);
        return convertToUserSubscriptionDTO(saved);
    }

    public List<UserSubscriptionDTO> getUserSubscriptions(Long userId) {
        return userSubscriptionRepository.findAllByUserId(userId)
                .stream()
                .map(this::convertToUserSubscriptionDTO)
                .collect(Collectors.toList());
    }

    public List<UserSubscriptionDTO> getActiveUserSubscriptions(Long userId) {
        return userSubscriptionRepository.findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now())
                .stream()
                .map(this::convertToUserSubscriptionDTO)
                .collect(Collectors.toList());
    }

    public List<UserSubscriptionDTO> getExpiredUserSubscriptions(Long userId) {
        return userSubscriptionRepository.findAllByUserId(userId)
                .stream()
                .filter(us -> AppConstants.SubscriptionStatus.EXPIRED.equals(us.getStatus()))
                .map(this::convertToUserSubscriptionDTO)
                .collect(Collectors.toList());
    }

    public List<UserSubscriptionDTO> getCancelledUserSubscriptions(Long userId) {
        return userSubscriptionRepository.findAllByUserId(userId)
                .stream()
                .filter(us -> AppConstants.SubscriptionStatus.CANCELLED.equals(us.getStatus()))
                .map(this::convertToUserSubscriptionDTO)
                .collect(Collectors.toList());
    }

    public UserSubscriptionDTO getCurrentSubscription(Long userId) {
        List<UserSubscription> active = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        if (active.isEmpty()) {
            throw new ResourceNotFoundException("No active subscription found");
        }

        return convertToUserSubscriptionDTO(active.get(0));
    }

    public SubscriptionStatusDTO getSubscriptionStatus(Long userId) {
        List<UserSubscription> active = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        if (active.isEmpty()) {
            return SubscriptionStatusDTO.builder()
                    .hasActiveSubscription(false)
                    .currentPlan(null)
                    .expiryDate(null)
                    .daysRemaining(0)
                    .status("NO_SUBSCRIPTION")
                    .canUpgrade(false)
                    .canRenew(false)
                    .availableFeatures(new ArrayList<>())
                    .build();
        }

        UserSubscription current = active.get(0);
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), current.getEndDate());

        List<String> features = current.getSubscription().getSubscriptionFeatures()
                .stream()
                .map(sf -> sf.getFeature().getName())
                .collect(Collectors.toList());

        return SubscriptionStatusDTO.builder()
                .hasActiveSubscription(true)
                .currentPlan(current.getSubscription().getName())
                .expiryDate(current.getEndDate())
                .daysRemaining((int) daysRemaining)
                .status(current.getStatus())
                .canUpgrade(canUpgrade(current.getSubscription().getId()))
                .canRenew(true)
                .availableFeatures(features)
                .build();
    }

    @Transactional
    public UserSubscriptionDTO renewSubscription(Long userId, Long subscriptionId) {
        List<UserSubscription> userSubs = userSubscriptionRepository.findAllByUserId(userId);

        UserSubscription toRenew = userSubs.stream()
                .filter(us -> us.getSubscription().getId().equals(subscriptionId))
                .filter(us -> AppConstants.SubscriptionStatus.EXPIRED.equals(us.getStatus()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No expired subscription found to renew"));

        return purchaseSubscription(userId, subscriptionId);
    }

    @Transactional
    public UserSubscriptionDTO upgradeSubscription(Long userId, Long newSubscriptionId) {
        // Cancel current active subscription
        List<UserSubscription> active = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        if (!active.isEmpty()) {
            active.forEach(us -> {
                us.setStatus(AppConstants.SubscriptionStatus.CANCELLED);
                userSubscriptionRepository.save(us);
            });
        }

        // Purchase new subscription
        return purchaseSubscription(userId, newSubscriptionId);
    }

    @Transactional
    public UserSubscriptionDTO downgradeSubscription(Long userId, Long newSubscriptionId) {
        return upgradeSubscription(userId, newSubscriptionId);
    }

    @Transactional
    public void cancelSubscription(Long userId, Long subscriptionId) {
        List<UserSubscription> userSubscriptions = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        userSubscriptions.stream()
                .filter(us -> us.getSubscription().getId().equals(subscriptionId))
                .findFirst()
                .ifPresent(us -> {
                    us.setStatus(AppConstants.SubscriptionStatus.CANCELLED);
                    userSubscriptionRepository.save(us);
                });
    }

    @Transactional
    public UserSubscriptionDTO reactivateSubscription(Long userId, Long subscriptionId) {
        List<UserSubscription> userSubs = userSubscriptionRepository.findAllByUserId(userId);

        UserSubscription toReactivate = userSubs.stream()
                .filter(us -> us.getSubscription().getId().equals(subscriptionId))
                .filter(us -> AppConstants.SubscriptionStatus.CANCELLED.equals(us.getStatus()))
                .filter(us -> us.getEndDate().isAfter(LocalDateTime.now()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No valid cancelled subscription found"));

        toReactivate.setStatus(AppConstants.SubscriptionStatus.ACTIVE);
        UserSubscription saved = userSubscriptionRepository.save(toReactivate);
        return convertToUserSubscriptionDTO(saved);
    }

    public SubscriptionUsageDTO getSubscriptionUsage(Long userId) {
        UserSubscription current = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now())
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription"));

        long totalDays = ChronoUnit.DAYS.between(current.getStartDate(), current.getEndDate());
        long daysUsed = ChronoUnit.DAYS.between(current.getStartDate(), LocalDateTime.now());
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), current.getEndDate());
        double utilization = (daysUsed / (double) totalDays) * 100;

        return SubscriptionUsageDTO.builder()
                .userId(userId)
                .subscriptionName(current.getSubscription().getName())
                .totalDays((int) totalDays)
                .daysUsed((int) daysUsed)
                .daysRemaining((int) daysRemaining)
                .utilizationPercentage(utilization)
                .lastAccessed(LocalDateTime.now())
                .featureAccessCount(current.getSubscription().getSubscriptionFeatures().size())
                .build();
    }

    public boolean hasFeatureAccess(Long userId, Long featureId) {
        List<UserSubscription> active = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        return active.stream()
                .anyMatch(us -> subscriptionFeatureRepository
                        .existsBySubscriptionIdAndFeatureId(us.getSubscription().getId(), featureId));
    }

    public List<FeatureDTO> getUserFeatures(Long userId) {
        List<UserSubscription> active = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        return active.stream()
                .flatMap(us -> us.getSubscription().getSubscriptionFeatures().stream())
                .map(sf -> convertFeatureToDTO(sf.getFeature()))
                .distinct()
                .collect(Collectors.toList());
    }

    public List<UserSubscriptionDTO> getSubscriptionHistory(Long userId, int page, int size) {
        // Simple pagination - for full implementation use PageRequest
        return userSubscriptionRepository.findAllByUserId(userId)
                .stream()
                .skip((long) page * size)
                .limit(size)
                .map(this::convertToUserSubscriptionDTO)
                .collect(Collectors.toList());
    }

    public List<SubscriptionDTO> getRecommendedSubscriptions(Long userId) {
        // Simple recommendation - return all active subscriptions user doesn't have
        List<UserSubscription> userSubs = userSubscriptionRepository
                .findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        Set<Long> userSubIds = userSubs.stream()
                .map(us -> us.getSubscription().getId())
                .collect(Collectors.toSet());

        return subscriptionRepository.findByActiveTrue()
                .stream()
                .filter(s -> !userSubIds.contains(s.getId()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SubscriptionDTO createSubscription(CreateSubscriptionRequest request) {
        Subscription subscription = new Subscription();
        subscription.setName(request.getName());
        subscription.setDescription(request.getDescription());
        subscription.setValidityDays(request.getValidityDays());
        subscription.setPrice(request.getPrice());
        subscription.setActive(request.getActive());

        Subscription saved = subscriptionRepository.save(subscription);

        // Add features
        for (Long featureId : request.getFeatureIds()) {
            Feature feature = featureRepository.findById(featureId)
                    .orElseThrow(() -> new ResourceNotFoundException("Feature not found: " + featureId));

            SubscriptionFeature sf = new SubscriptionFeature();
            sf.setSubscription(saved);
            sf.setFeature(feature);
            subscriptionFeatureRepository.save(sf);
        }

        return convertToDTO(saved);
    }

    @Transactional
    public SubscriptionDTO updateSubscription(Long id, UpdateSubscriptionRequest request) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.SUBSCRIPTION_NOT_FOUND));

        if (request.getName() != null) subscription.setName(request.getName());
        if (request.getDescription() != null) subscription.setDescription(request.getDescription());
        if (request.getValidityDays() != null) subscription.setValidityDays(request.getValidityDays());
        if (request.getPrice() != null) subscription.setPrice(request.getPrice());
        if (request.getActive() != null) subscription.setActive(request.getActive());

        Subscription updated = subscriptionRepository.save(subscription);
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ErrorMessages.SUBSCRIPTION_NOT_FOUND));
        subscription.setActive(false);
        subscriptionRepository.save(subscription);
    }

    public List<SubscriptionDTO> getAllSubscriptions() {
        return subscriptionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SubscriptionStatisticsDTO getSubscriptionStatistics() {
        List<UserSubscription> all = userSubscriptionRepository.findAll();

        long total = all.size();
        long active = all.stream().filter(us -> AppConstants.SubscriptionStatus.ACTIVE.equals(us.getStatus())).count();
        long expired = all.stream().filter(us -> AppConstants.SubscriptionStatus.EXPIRED.equals(us.getStatus())).count();
        long cancelled = all.stream().filter(us -> AppConstants.SubscriptionStatus.CANCELLED.equals(us.getStatus())).count();

        double totalRevenue = all.stream()
                .mapToDouble(us -> us.getSubscription().getPrice())
                .sum();

        return SubscriptionStatisticsDTO.builder()
                .totalSubscriptions(total)
                .activeSubscriptions(active)
                .expiredSubscriptions(expired)
                .cancelledSubscriptions(cancelled)
                .totalRevenue(totalRevenue)
                .build();
    }

    public List<FeatureDTO> getSubscriptionFeatures(Long subscriptionId) {
        return subscriptionFeatureRepository.findBySubscriptionId(subscriptionId)
                .stream()
                .map(sf -> convertFeatureToDTO(sf.getFeature()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateExpiredSubscriptions() {
        List<UserSubscription> expiredSubscriptions = userSubscriptionRepository
                .findExpiredSubscriptions(
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now());

        expiredSubscriptions.forEach(us -> {
            us.setStatus(AppConstants.SubscriptionStatus.EXPIRED);
            userSubscriptionRepository.save(us);
        });
    }

    private boolean canUpgrade(Long currentSubscriptionId) {
        Subscription current = subscriptionRepository.findById(currentSubscriptionId).orElse(null);
        if (current == null) return false;

        return subscriptionRepository.findByActiveTrue()
                .stream()
                .anyMatch(s -> s.getPrice() > current.getPrice());
    }

    private SubscriptionDTO convertToDTO(Subscription subscription) {
        return new SubscriptionDTO(
                subscription.getId(),
                subscription.getName(),
                subscription.getDescription(),
                subscription.getValidityDays(),
                subscription.getPrice(),
                subscription.getActive()
        );
    }

    private UserSubscriptionDTO convertToUserSubscriptionDTO(UserSubscription userSubscription) {
        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), userSubscription.getEndDate());

        return new UserSubscriptionDTO(
                userSubscription.getId(),
                userSubscription.getUser().getId(),
                userSubscription.getSubscription().getId(),
                userSubscription.getSubscription().getName(),
                userSubscription.getStartDate(),
                userSubscription.getEndDate(),
                userSubscription.getStatus(),
                (int) Math.max(0, daysRemaining)
        );
    }

    private FeatureDTO convertFeatureToDTO(Feature feature) {
        return new FeatureDTO(
                feature.getId(),
                feature.getName(),
                feature.getEndpoint(),
                feature.getHttpMethod(),
                feature.getDescription(),
                feature.getActive()
        );
    }
}