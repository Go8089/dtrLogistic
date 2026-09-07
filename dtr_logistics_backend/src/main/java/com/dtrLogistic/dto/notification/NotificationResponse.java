package com.dtrLogistic.dto.notification;

import com.dtrLogistic.notification.NotificationChannel;
import com.dtrLogistic.notification.NotificationStatus;
import com.dtrLogistic.notification.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;

    private NotificationType type;

    private NotificationChannel channel;

    private NotificationStatus status;

    private String title;

    private String message;

    private String referenceType;

    private Long referenceId;

    private boolean read;

    private LocalDateTime readAt;

    private LocalDateTime sentAt;

    private LocalDateTime createdAt;
}