  
package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Notification;
import com.dtrLogistic.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByRecipientOrderByCreatedAtDesc(
            User recipient,
            Pageable pageable
    );

    List<Notification> findByRecipientAndReadAtIsNullOrderByCreatedAtDesc(
            User recipient
    );

    Optional<Notification> findByIdAndRecipient(
            Long id,
            User recipient
    );

    long countByRecipientAndReadAtIsNull(
            User recipient
    );

    @Modifying
@Query("""
    UPDATE Notification n
    SET n.readAt = CURRENT_TIMESTAMP
    WHERE n.recipient = :recipient
      AND n.readAt IS NULL
""")
int markAllAsRead(@Param("recipient") User recipient);
}
