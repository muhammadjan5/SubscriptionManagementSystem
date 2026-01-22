package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubscriptionStatisticsDTO {
    private Long totalSubscriptions;
    private Long activeSubscriptions;
    private Long expiredSubscriptions;
    private Long cancelledSubscriptions;
    private Double totalRevenue;
    private Double monthlyRevenue;
    private Integer totalUsers;
    private Integer activeUsers;
    private String mostPopularPlan;
    private List<PlanStatistic> planStatistics;
}
