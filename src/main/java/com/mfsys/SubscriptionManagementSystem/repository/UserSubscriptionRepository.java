package com.mfsys.SubscriptionManagementSystem.repository;

import com.mfsys.SubscriptionManagementSystem.entity.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {

    @Query("SELECT us FROM UserSubscription us " +
            "WHERE us.user.id = :userId " +
            "AND us.status = :status " +
            "AND us.endDate >= :currentDate " +
            "ORDER BY us.endDate DESC")
    List<UserSubscription> findActiveSubscriptionsByUserId(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("currentDate") LocalDateTime currentDate
    );

    @Query("SELECT us FROM UserSubscription us " +
            "WHERE us.user.id = :userId " +
            "ORDER BY us.createdAt DESC")
    List<UserSubscription> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT us FROM UserSubscription us " +
            "WHERE us.status = :status " +
            "AND us.endDate < :currentDate")
    List<UserSubscription> findExpiredSubscriptions(
            @Param("status") String status,
            @Param("currentDate") LocalDateTime currentDate
    );
}
