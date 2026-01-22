package com.mfsys.SubscriptionManagementSystem.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateSubscriptionRequest {

    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    private String name;

    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
    private String description;

    @Min(value = 1, message = "Validity days must be at least 1")
    @Max(value = 365, message = "Validity days cannot exceed 365")
    private Integer validityDays;

    @DecimalMin(value = "0.0", message = "Price must be positive")
    private Double price;

    private Boolean active;

    private List<Long> featureIds;
}
