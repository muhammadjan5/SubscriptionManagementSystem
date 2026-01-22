package com.mfsys.SubscriptionManagementSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpgradeSubscriptionRequest {

    @NotNull(message = "New subscription ID is required")
    @Positive(message = "Subscription ID must be positive")
    private Long newSubscriptionId;
}