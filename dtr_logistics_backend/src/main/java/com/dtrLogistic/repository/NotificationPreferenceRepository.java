
package com.dtrLogistic.repository;

import com.dtrLogistic.entity.NotificationPreference;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationPreferenceRepository
        extends JpaRepository<NotificationPreference, Long> {

    Optional<NotificationPreference> findByUser(User user);

    Optional<NotificationPreference> findByUserId(Long userId);

    boolean existsByUser(User user);
}