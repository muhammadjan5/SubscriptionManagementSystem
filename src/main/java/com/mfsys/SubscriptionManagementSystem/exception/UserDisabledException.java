package com.mfsys.SubscriptionManagementSystem.exception;

public class UserDisabledException extends RuntimeException {
    public UserDisabledException(String message) {
        super(message);
    }
}