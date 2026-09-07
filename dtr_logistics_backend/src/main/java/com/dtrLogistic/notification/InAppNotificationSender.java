package com.dtrLogistic.notification;

import com.dtrLogistic.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class InAppNotificationSender implements NotificationSender {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.IN_APP;
    }

    @Override
    public void send(Notification notification) {
        // In-App notification is already stored in the database.
        // The frontend can retrieve it through the notification API.
    }
}