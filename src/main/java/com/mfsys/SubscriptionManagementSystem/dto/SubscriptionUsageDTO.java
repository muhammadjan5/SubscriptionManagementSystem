package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionUsageDTO {
    private Long userId;
    private String subscriptionName;
    private Integer totalDays;
    private Integer daysUsed;
    private Integer daysRemaining;
    private Double utilizationPercentage;
    private LocalDateTime lastAccessed;
    private Integer featureAccessCount;
}