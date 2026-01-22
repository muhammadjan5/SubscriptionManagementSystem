package com.mfsys.SubscriptionManagementSystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DowngradeSubscriptionRequest {

    @NotNull(message = "New subscription ID is required")
    @Positive(message = "Subscription ID must be positive")
    private Long newSubscriptionId;
}
