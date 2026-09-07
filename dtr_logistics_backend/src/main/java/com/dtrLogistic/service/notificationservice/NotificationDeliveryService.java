package com.dtrLogistic.service.notificationservice;

import com.dtrLogistic.entity.Notification;
import com.dtrLogistic.entity.NotificationPreference;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.notification.NotificationChannel;
import com.dtrLogistic.notification.NotificationSender;
import com.dtrLogistic.notification.NotificationStatus;
import com.dtrLogistic.notification.NotificationType;
import com.dtrLogistic.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationDeliveryService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceService notificationPreferenceService;
    private final List<NotificationSender> notificationSenders;

    @Transactional
    public void send(
            User recipient,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId) {

        // In-App is ALWAYS sent
        deliver(
                recipient,
                type,
                NotificationChannel.IN_APP,
                title,
                message,
                referenceType,
                referenceId
        );

        // Get current external preference
        NotificationPreference preference =
                notificationPreferenceService
                        .getOrCreatePreferences(recipient.getEmail());

        NotificationChannel externalChannel =
                preference.getPreferredExternalChannel();

        // Send only the selected external channel
        if (externalChannel != null
                && externalChannel != NotificationChannel.IN_APP) {

            deliver(
                    recipient,
                    type,
                    externalChannel,
                    title,
                    message,
                    referenceType,
                    referenceId
            );
        }
    }

    private void deliver(
            User recipient,
            NotificationType type,
            NotificationChannel channel,
            String title,
            String message,
            String referenceType,
            Long referenceId) {

        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .channel(channel)
                .status(NotificationStatus.PENDING)
                .title(title)
                .message(message)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .attemptCount(0)
                .build();

        notificationRepository.save(notification);

        NotificationSender sender = notificationSenders.stream()
                .filter(s -> s.getChannel() == channel)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No notification sender configured for channel: "
                                        + channel
                        ));

        try {
            notification.setAttemptCount(
                    notification.getAttemptCount() + 1
            );

            notification.setLastAttemptAt(LocalDateTime.now());

            sender.send(notification);

            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setFailureReason(null);

        } catch (Exception ex) {

            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(
                    ex.getMessage() != null
                            ? ex.getMessage()
                            : "Notification delivery failed"
            );
        }

        notificationRepository.save(notification);
    }
}