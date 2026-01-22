package com.mfsys.SubscriptionManagementSystem.repository;

import com.mfsys.SubscriptionManagementSystem.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByName(String name);
    List<Subscription> findByActiveTrue();
}
