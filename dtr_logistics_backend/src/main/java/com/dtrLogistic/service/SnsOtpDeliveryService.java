package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
//import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;

//import java.util.Map;

@Service
@Profile("aws")
public class SnsOtpDeliveryService
        implements OtpDeliveryService {

    private final SnsClient snsClient;

    public SnsOtpDeliveryService(
            SnsClient snsClient
    ) {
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

        String message =
                "DTR Logistics OTP: "
                + otp
                + ". Valid for 1 minute. "
                + "Do not share this OTP.";

        PublishRequest request =
                PublishRequest.builder()
                        .phoneNumber(user.getPhoneNumber())
                        .message(message)
                        .build();

        snsClient.publish(request);
    }
}