package com.mfsys.SubscriptionManagementSystem.repository;

import com.mfsys.SubscriptionManagementSystem.entity.SubscriptionFeature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionFeatureRepository extends JpaRepository<SubscriptionFeature, Long> {

    @Query("SELECT sf FROM SubscriptionFeature sf " +
            "WHERE sf.subscription.id = :subscriptionId")
    List<SubscriptionFeature> findBySubscriptionId(@Param("subscriptionId") Long subscriptionId);

    @Query("SELECT CASE WHEN COUNT(sf) > 0 THEN true ELSE false END " +
            "FROM SubscriptionFeature sf " +
            "WHERE sf.subscription.id = :subscriptionId " +
            "AND sf.feature.id = :featureId")
    boolean existsBySubscriptionIdAndFeatureId(
            @Param("subscriptionId") Long subscriptionId,
            @Param("featureId") Long featureId
    );
}
