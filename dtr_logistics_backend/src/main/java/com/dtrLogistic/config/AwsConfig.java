package com.dtrLogistic.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
public class AwsConfig {

    @Value("${aws.region}")
    private String awsRegion;

    @Bean
    public Region awsRegion() {
        return Region.of(awsRegion);
    }

    @Bean
    public SesV2Client sesV2Client(Region region) {
        return SesV2Client.builder()
                .region(region)
                .build();
    }

    @Bean
    public SnsClient snsClient(Region region) {
        return SnsClient.builder()
                .region(region)
                .build();
    }
}