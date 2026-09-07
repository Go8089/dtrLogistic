package com.dtrLogistic.service.notificationservice;

import com.dtrLogistic.dto.notification.NotificationResponse;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.exception.ResourceNotFoundException;
import com.dtrLogistic.repository.NotificationRepository;
import com.dtrLogistic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dtrLogistic.dto.notification.NotificationResponse;
import com.dtrLogistic.entity.Notification;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return notificationRepository
                .countByRecipientAndReadAtIsNull(user);
    }

    @Transactional(readOnly = true)
public Page<NotificationResponse> getNotifications(
        String email,
        Pageable pageable) {

    User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    return notificationRepository
            .findByRecipientOrderByCreatedAtDesc(user, pageable)
            .map(this::toResponse);
}

private NotificationResponse toResponse(Notification notification) {

    return NotificationResponse.builder()
            .id(notification.getId())
            .type(notification.getType())
            .channel(notification.getChannel())
            .status(notification.getStatus())
            .title(notification.getTitle())
            .message(notification.getMessage())
            .referenceType(notification.getReferenceType())
            .referenceId(notification.getReferenceId())
            .read(notification.getReadAt() != null)
            .readAt(notification.getReadAt())
            .sentAt(notification.getSentAt())
            .createdAt(notification.getCreatedAt())
            .build();
}

@Transactional
public void markAsRead(String email, Long notificationId) {

    User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    Notification notification =
            notificationRepository.findByIdAndRecipient(
                    notificationId,
                    user
            ).orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Notification not found"));

    if (notification.getReadAt() == null) {
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
}

@Transactional
public void markAllAsRead(String email) {

    User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found"));

    notificationRepository.markAllAsRead(user);
}
}

