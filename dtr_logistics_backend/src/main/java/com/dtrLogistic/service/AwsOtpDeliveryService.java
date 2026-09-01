
package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import org.springframework.stereotype.Service;

@Service
public class AwsOtpDeliveryService
        implements OtpDeliveryService {

    private final AwsSesOtpDeliveryService
            sesDeliveryService;

    private final AwsSnsOtpDeliveryService
            snsDeliveryService;

    public AwsOtpDeliveryService(
            AwsSesOtpDeliveryService sesDeliveryService,
            AwsSnsOtpDeliveryService snsDeliveryService
    ) {
        this.sesDeliveryService =
                sesDeliveryService;

        this.snsDeliveryService =
                snsDeliveryService;
    }

    @Override
    public void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    ) {

        switch (channel) {

            case EMAIL ->
                    sesDeliveryService.send(
                            user,
                            otp
                    );

            case SMS ->
                    snsDeliveryService.send(
                            user,
                            otp
                    );

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported OTP channel"
                    );
        }
    }
}