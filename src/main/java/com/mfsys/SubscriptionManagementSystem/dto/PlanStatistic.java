package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlanStatistic {
    private String planName;
    private Long subscriberCount;
    private Double revenue;
    private Double percentage;
}
