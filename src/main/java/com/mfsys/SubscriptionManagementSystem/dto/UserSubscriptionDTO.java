package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSubscriptionDTO {
    private Long id;
    private Long userId;
    private Long subscriptionId;
    private String subscriptionName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private Integer daysRemaining;

}