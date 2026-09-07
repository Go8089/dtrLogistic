package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import com.dtrLogistic.service.notificationservice.SesOtpDeliveryService;
import com.dtrLogistic.service.notificationservice.SnsOtpDeliveryService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("aws")
public class OtpDeliveryRouter
        implements OtpDeliveryService {

    private final SesOtpDeliveryService sesService;
    private final SnsOtpDeliveryService snsService;

    public OtpDeliveryRouter(
            SesOtpDeliveryService sesService,
            SnsOtpDeliveryService snsService
    ) {
        this.sesService = sesService;
        this.snsService = snsService;
    }

    @Override
    public void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    ) {

        if (channel == OtpChannel.EMAIL) {
            sesService.sendOtp(
                    user,
                    channel,
                    otp
            );
            return;
        }

        if (channel == OtpChannel.SMS) {
            snsService.sendOtp(
                    user,
                    channel,
                    otp
            );
            return;
        }

        throw new IllegalArgumentException(
                "Unsupported OTP channel"
        );
    }
}