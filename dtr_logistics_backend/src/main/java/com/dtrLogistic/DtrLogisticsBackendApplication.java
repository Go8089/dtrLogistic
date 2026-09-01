package com.dtrLogistic;

import com.dtrLogistic.config.OtpProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(OtpProperties.class)
public class DtrLogisticsBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                DtrLogisticsBackendApplication.class,
                args
        );
    }
}