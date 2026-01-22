package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionStatusDTO {
    private Boolean hasActiveSubscription;
    private String currentPlan;
    private LocalDateTime expiryDate;
    private Integer daysRemaining;
    private String status;
    private Boolean canUpgrade;
    private Boolean canRenew;
    private List<String> availableFeatures;
}
