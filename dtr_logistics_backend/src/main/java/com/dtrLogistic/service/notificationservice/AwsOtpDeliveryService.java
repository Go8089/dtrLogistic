
package com.dtrLogistic.service.notificationservice;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.service.OtpDeliveryService;

import org.springframework.stereotype.Service;

@Service
public class AwsOtpDeliveryService
        implements OtpDeliveryService {

    private final SesOtpDeliveryService
            sesDeliveryService;

    private final SnsOtpDeliveryService
            snsDeliveryService;

    public AwsOtpDeliveryService(
            SesOtpDeliveryService sesDeliveryService,
            SnsOtpDeliveryService snsDeliveryService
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
                    sesDeliveryService.sendOtp(
                            user,
                            channel,
                            otp
                    );

            case SMS ->
                    snsDeliveryService.sendOtp(
                            user,
                            channel,
                            otp
                    );

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported OTP channel"
                    );
        }
    }
}