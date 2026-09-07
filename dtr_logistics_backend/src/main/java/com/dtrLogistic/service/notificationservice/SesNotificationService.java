package com.dtrLogistic.service.notificationservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.Destination;
import software.amazon.awssdk.services.sesv2.model.EmailContent;
import software.amazon.awssdk.services.sesv2.model.Message;
import software.amazon.awssdk.services.sesv2.model.SendEmailRequest;


@Service
public class SesNotificationService {

    private final SesV2Client sesClient;
     private final String fromEmail;

    public SesNotificationService(
            SesV2Client sesClient,
            @Value("${aws.ses.from-email}") String fromEmail
    ) {
        this.sesClient = sesClient;
        this.fromEmail = fromEmail;
    }

    public void sendEmail(
            String email,
            String subject,
            String message
    ) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "User email is not available"
            );
        }

        Destination destination =
                Destination.builder()
                        .toAddresses(email)
                        .build();

        Content subjectContent =
                Content.builder()
                        .data(subject)
                        .charset("UTF-8")
                        .build();

        Content bodyContent =
                Content.builder()
                        .data(message)
                        .charset("UTF-8")
                        .build();

        Body body =
                Body.builder()
                        .text(bodyContent)
                        .build();

        Message emailMessage =
                Message.builder()
                        .subject(subjectContent)
                        .body(body)
                        .build();

        EmailContent emailContent =
                EmailContent.builder()
                        .simple(emailMessage)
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