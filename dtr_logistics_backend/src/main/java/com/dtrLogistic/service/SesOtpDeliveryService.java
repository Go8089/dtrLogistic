package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.Destination;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.Message;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;

@Service
@Profile("aws")
public class SesOtpDeliveryService
        implements OtpDeliveryService {

    private final SesV2Client sesClient;

    @Value("${aws.ses.from-email}")
    private String fromEmail;

    public SesOtpDeliveryService(
            SesV2Client sesClient
    ) {
        this.sesClient = sesClient;
    }

    @Override
    public void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    ) {

        if (channel != OtpChannel.EMAIL) {
            throw new IllegalArgumentException(
                    "SES can only deliver EMAIL OTPs"
            );
        }

        String subject =
                "DTR Logistics - Verification OTP";

        String body =
                "Hello " + user.getFirstName() + ",\n\n"
                + "Your DTR Logistics verification OTP is: "
                + otp + "\n\n"
                + "This OTP is valid for 1 minute.\n\n"
                + "If you did not request this OTP, "
                + "please ignore this email.\n\n"
                + "DTR Logistics";

        Destination destination =
                Destination.builder()
                        .toAddresses(user.getEmail())
                        .build();

        Content subjectContent =
                Content.builder()
                        .data(subject)
                        .charset("UTF-8")
                        .build();

        Content bodyContent =
                Content.builder()
                        .data(body)
                        .charset("UTF-8")
                        .build();

        Body emailBody =
                Body.builder()
                        .text(bodyContent)
                        .build();

        Message message =
                Message.builder()
                        .subject(subjectContent)
                        .body(emailBody)
                        .build();

        EmailContent emailContent =
                EmailContent.builder()
                        .simple(message)
                        .build();

        SendEmailRequest request =
                SendEmailRequest.builder()
                        .fromEmailAddress(fromEmail)
                        .destination(destination)
                        .content(emailContent)
                        .build();

        sesClient.sendEmail(request);
    }
}