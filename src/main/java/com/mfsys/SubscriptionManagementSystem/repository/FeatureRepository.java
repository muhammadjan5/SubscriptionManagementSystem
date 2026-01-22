package com.mfsys.SubscriptionManagementSystem.repository;

import com.mfsys.SubscriptionManagementSystem.entity.Feature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeatureRepository extends JpaRepository<Feature, Long> {

    @Query("SELECT f FROM Feature f " +
            "WHERE f.endpoint = :endpoint " +
            "AND f.httpMethod = :httpMethod " +
            "AND f.active = true")
    Optional<Feature> findByEndpointAndHttpMethod(
            @Param("endpoint") String endpoint,
            @Param("httpMethod") String httpMethod
    );

    List<Feature> findByActiveTrue();

    List<Feature> findAllByHttpMethodIgnoreCase(String httpMethod);
}
