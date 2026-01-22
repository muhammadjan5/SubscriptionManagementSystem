package com.mfsys.SubscriptionManagementSystem.repository;

import com.mfsys.SubscriptionManagementSystem.entity.User; // ✅ Correct
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByUsername(String username);
}
