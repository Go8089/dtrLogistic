package com.dtrLogistic.service;

import com.dtrLogistic.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

@Service
public class AwsSesOtpDeliveryService {

    private final SesClient sesClient;

    private final String fromEmail;

    public AwsSesOtpDeliveryService(
            SesClient sesClient,
            @Value("${aws.ses.from-email}")
            String fromEmail
    ) {
        this.sesClient = sesClient;
        this.fromEmail = fromEmail;
    }

    public void send(
            User user,
            String otp
    ) {

        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            throw new IllegalArgumentException(
                    "User email is not available"
            );
        }

        Destination destination =
                Destination.builder()
                        .toAddresses(
                                user.getEmail()
                        )
                        .build();

        Content subject =
                Content.builder()
                        .data("DTR Logistics verification code")
                        .build();

        Content body =
                Content.builder()
                        .data(
                                "Your DTR Logistics verification code is: "
                                        + otp
                                        + "\n\n"
                                        + "This code expires in 1 minute."
                        )
                        .build();

        Body messageBody =
                Body.builder()
                        .text(body)
                        .build();

        Message message =
                Message.builder()
                        .subject(subject)
                        .body(messageBody)
                        .build();

        SendEmailRequest request =
                SendEmailRequest.builder()
                        .source(fromEmail)
                        .destination(destination)
                        .message(message)
                        .build();

        sesClient.sendEmail(request);
    }
}