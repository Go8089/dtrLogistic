
package com.dtrLogistic.repository;

import com.dtrLogistic.entity.CustomerProfile;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository
        extends JpaRepository<CustomerProfile, Long> {

    Optional<CustomerProfile> findByUser(User user);

    Optional<CustomerProfile> findByUserId(Long userId);

    boolean existsByUser(User user);
}