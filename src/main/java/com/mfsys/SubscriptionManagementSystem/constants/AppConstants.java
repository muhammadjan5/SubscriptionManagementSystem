package com.mfsys.SubscriptionManagementSystem.constants;

public class AppConstants {
    public static final class JWT {
        public static final String SECRET_KEY = "your-256-bit-secret-key-change-this-in-production";
        public static final long EXPIRATION_TIME = 86400000; // 24 hours in milliseconds
        public static final String TOKEN_PREFIX = "Bearer ";
        public static final String HEADER_STRING = "Authorization";
        public static final String CLAIM_USER_ID = "userId";
        public static final String CLAIM_USERNAME = "username";
        public static final String CLAIM_EMAIL = "email";
    }

    // Subscription Status Constants
    public static final class SubscriptionStatus {
        public static final String ACTIVE = "ACTIVE";
        public static final String EXPIRED = "EXPIRED";
        public static final String CANCELLED = "CANCELLED";
    }

    // Error Messages
    public static final class ErrorMessages {
        public static final String INVALID_CREDENTIALS = "Invalid username or password";
        public static final String USER_NOT_FOUND = "User not found";
        public static final String SUBSCRIPTION_EXPIRED = "Your subscription has expired. Please renew to continue.";
        public static final String NO_ACTIVE_SUBSCRIPTION = "No active subscription found. Please purchase a subscription.";
        public static final String UNAUTHORIZED_ACCESS = "You are not authorized to access this resource";
        public static final String FEATURE_NOT_ALLOWED = "Your subscription does not include access to this feature";
        public static final String INVALID_TOKEN = "Invalid or expired authentication token";
        public static final String USER_DISABLED = "User account is disabled";
        public static final String SUBSCRIPTION_NOT_FOUND = "Subscription plan not found";
        public static final String DUPLICATE_USERNAME = "Username already exists";
        public static final String DUPLICATE_EMAIL = "Email already exists";
    }

    // Success Messages
    public static final class SuccessMessages {
        public static final String LOGIN_SUCCESS = "Login successful";
        public static final String REGISTRATION_SUCCESS = "User registered successfully";
        public static final String SUBSCRIPTION_PURCHASED = "Subscription purchased successfully";
        public static final String SUBSCRIPTION_CANCELLED = "Subscription cancelled successfully";
    }

    // API Endpoints
    public static final class Endpoints {
        public static final String AUTH_BASE = "/api/auth";
        public static final String LOGIN = "/login";
        public static final String REGISTER = "/register";
        public static final String SUBSCRIPTION_BASE = "/api/subscriptions";
        public static final String USER_BASE = "/api/users";
        public static final String FEATURE_BASE = "/api/features";
    }

    // HTTP Methods
    public static final class HttpMethods {
        public static final String GET = "GET";
        public static final String POST = "POST";
        public static final String PUT = "PUT";
        public static final String DELETE = "DELETE";
        public static final String PATCH = "PATCH";
    }
}

