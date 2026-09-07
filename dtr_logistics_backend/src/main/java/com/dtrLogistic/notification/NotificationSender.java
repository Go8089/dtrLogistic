package com.dtrLogistic.notification;

import com.dtrLogistic.entity.Notification;

public interface NotificationSender {

    NotificationChannel getChannel();

    void send(Notification notification);
}
