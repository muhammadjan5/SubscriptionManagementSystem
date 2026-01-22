package com.mfsys.SubscriptionManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private ErrorResponse timestamp;
    private Integer status;
    private String error;
    private String message;
    private String path;

    public static ErrorResponse now() {
        return null;
    }
}