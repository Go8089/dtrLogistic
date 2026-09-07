package com.dtrLogistic.notification;

import com.dtrLogistic.entity.Notification;
import com.dtrLogistic.service.notificationservice.SnsOtpDeliveryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmsNotificationSender implements NotificationSender {

    private final SnsOtpDeliveryService snsSmsService;

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(Notification notification) {

        snsSmsService.sendSms(
                notification.getRecipient().getPhoneNumber(),
                notification.getMessage()
        );
    }
}