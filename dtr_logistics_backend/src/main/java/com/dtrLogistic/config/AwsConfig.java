package com.dtrLogistic.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
public class AwsConfig {

    @Bean
    public Region awsRegion(
            @Value("${aws.region}") String region
    ) {
        return Region.of(region);
    }

    @Bean
    public SesClient sesClient(
            Region awsRegion
    ) {
        return SesClient.builder()
                .region(awsRegion)
                .build();
    }

    @Bean
    public SnsClient snsClient(
            Region awsRegion
    ) {
        return SnsClient.builder()
                .region(awsRegion)
                .build();
    }
}