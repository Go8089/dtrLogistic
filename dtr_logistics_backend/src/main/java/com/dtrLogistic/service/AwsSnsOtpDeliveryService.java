package com.dtrLogistic.service;

import com.dtrLogistic.entity.User;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
public class AwsSnsOtpDeliveryService {

    private final SnsClient snsClient;

    public AwsSnsOtpDeliveryService(
            SnsClient snsClient
    ) {
        this.snsClient = snsClient;
    }

    public void send(
            User user,
            String otp
    ) {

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
                "Your DTR Logistics verification code is "
                        + otp
                        + ". It expires in 1 minute.";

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
}