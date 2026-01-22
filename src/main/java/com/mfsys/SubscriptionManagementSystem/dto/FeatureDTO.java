package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeatureDTO {
    private Long id;
    private String name;
    private String endpoint;
    private String httpMethod;
    private String description;
    private Boolean active;
}