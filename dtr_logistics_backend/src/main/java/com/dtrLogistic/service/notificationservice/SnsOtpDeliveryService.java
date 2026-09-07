package com.dtrLogistic.service.notificationservice;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.service.OtpDeliveryService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
@Profile("aws")
public class SnsOtpDeliveryService implements OtpDeliveryService {

    private final SnsClient snsClient;

    public SnsOtpDeliveryService(SnsClient snsClient) {
        this.snsClient = snsClient;
    }

    @Override
    public void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    ) {

        if (channel != OtpChannel.SMS) {
            throw new IllegalArgumentException(
                    "SNS can only deliver SMS OTPs"
            );
        }

        if (user.getPhoneNumber() == null ||
                user.getPhoneNumber().isBlank()) {

            throw new IllegalArgumentException(
                    "User phone number is not available"
            );
        }

        String phoneNumber =
                normalizeIndianPhoneNumber(
                        user.getPhoneNumber()
                );

        String message =
                "DTR Logistics OTP: "
                + otp
                + ". Valid for 1 minute. "
                + "Do not share this OTP.";

        PublishRequest request =
                PublishRequest.builder()
                        .phoneNumber(phoneNumber)
                        .message(message)
                        .build();

        snsClient.publish(request);
    }

    private String normalizeIndianPhoneNumber(
            String phoneNumber
    ) {

        String value =
                phoneNumber
                        .trim()
                        .replaceAll("[\\s()-]", "");

        if (value.startsWith("+91")) {
            return value;
        }

        if (value.startsWith("91")
                && value.length() == 12) {

            return "+" + value;
        }

        if (value.matches("\\d{10}")) {
            return "+91" + value;
        }

        throw new IllegalArgumentException(
                "Invalid Indian phone number"
        );
    }

    public void sendSms(String phoneNumber, String message) {

    if (phoneNumber == null || phoneNumber.isBlank()) {
        throw new IllegalArgumentException(
                "User phone number is not available"
        );
    }

    String normalizedPhone =
            normalizeIndianPhoneNumber(phoneNumber);

    PublishRequest request =
            PublishRequest.builder()
                    .phoneNumber(normalizedPhone)
                    .message(message)
                    .build();

    snsClient.publish(request);
}
}