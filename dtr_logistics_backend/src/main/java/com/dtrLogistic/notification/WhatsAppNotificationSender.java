package com.dtrLogistic.notification;

import com.dtrLogistic.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class WhatsAppNotificationSender implements NotificationSender {

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.WHATSAPP;
    }

    @Override
    public void send(Notification notification) {

        /*
         * WhatsApp provider integration will be added here.
         *
         * Example future providers:
         * - Meta WhatsApp Business Platform
         * - Twilio WhatsApp
         *
         * Do not send anything yet.
         */
    }
}