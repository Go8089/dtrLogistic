
package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("dev")
public class DevOtpDeliveryService
        implements OtpDeliveryService {

    @Override
    public void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    ) {

        /*
         * DEVELOPMENT ONLY.
         *
         * This will be replaced by AWS SES/SNS in Phase 3.
         */
        System.out.println(
                "[DEV OTP] channel=" + channel +
                ", user=" + user.getId() +
                ", otp=" + otp
        );
    }
}