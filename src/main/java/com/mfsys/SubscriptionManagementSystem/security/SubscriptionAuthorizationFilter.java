package com.mfsys.SubscriptionManagementSystem.security;

import com.mfsys.SubscriptionManagementSystem.constants.AppConstants;
import com.mfsys.SubscriptionManagementSystem.entity.Feature;
import com.mfsys.SubscriptionManagementSystem.entity.UserSubscription;
import com.mfsys.SubscriptionManagementSystem.exception.FeatureNotAllowedException;
import com.mfsys.SubscriptionManagementSystem.exception.SubscriptionExpiredException;
import com.mfsys.SubscriptionManagementSystem.repository.FeatureRepository;
import com.mfsys.SubscriptionManagementSystem.repository.UserSubscriptionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SubscriptionAuthorizationFilter extends OncePerRequestFilter {

    private final UserSubscriptionRepository userSubscriptionRepository;
    private final FeatureRepository featureRepository;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Long userId = (Long) request.getAttribute("userId");

        // If no user (public endpoint or non-auth request), continue
        if (userId == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Fetch active subscriptions for user
        List<UserSubscription> activeSubscriptions =
                userSubscriptionRepository.findActiveSubscriptionsByUserId(
                        userId,
                        AppConstants.SubscriptionStatus.ACTIVE,
                        LocalDateTime.now()
                );

        if (activeSubscriptions.isEmpty()) {
            throw new SubscriptionExpiredException(AppConstants.ErrorMessages.NO_ACTIVE_SUBSCRIPTION);
        }

        // Determine requested URL + HTTP method
        String requestUri = request.getRequestURI();
        String httpMethod = request.getMethod();

        // Fetch all features matching only by method first
        List<Feature> methodFilteredFeatures =
                featureRepository.findAllByHttpMethodIgnoreCase(httpMethod);

        Feature matchedFeature = methodFilteredFeatures.stream()
                .filter(f -> pathMatcher.match(f.getEndpoint(), requestUri))
                .findFirst()
                .orElse(null);

        // If no feature maps to this endpoint/method → allow
        // Means endpoint does not need subscription restriction
        if (matchedFeature != null) {
            boolean hasAccess = activeSubscriptions.stream()
                    .anyMatch(userSub ->
                            userSub.getSubscription()
                                    .getSubscriptionFeatures()
                                    .stream()
                                    .anyMatch(sf -> sf.getFeature().getId()
                                            .equals(matchedFeature.getId()))
                    );

            if (!hasAccess) {
                throw new FeatureNotAllowedException(AppConstants.ErrorMessages.FEATURE_NOT_ALLOWED);
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Allow auth + public endpoints
        return path.startsWith(AppConstants.Endpoints.AUTH_BASE) ||
                path.startsWith(AppConstants.Endpoints.SUBSCRIPTION_BASE + "/available") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/public") ||
                path.startsWith("/error");
    }
}
