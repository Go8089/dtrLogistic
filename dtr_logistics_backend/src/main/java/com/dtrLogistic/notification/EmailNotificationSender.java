package com.dtrLogistic.notification;

import com.dtrLogistic.entity.Notification;
import com.dtrLogistic.service.notificationservice.SesNotificationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final SesNotificationService sesEmailService;

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification notification) {

        sesEmailService.sendEmail(
                notification.getRecipient().getEmail(),
                notification.getTitle(),
                notification.getMessage()
        );
    }
}
