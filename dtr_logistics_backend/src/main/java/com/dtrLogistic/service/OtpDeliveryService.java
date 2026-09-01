package com.dtrLogistic.service;

import com.dtrLogistic.entity.OtpChannel;
import com.dtrLogistic.entity.User;

public interface OtpDeliveryService {

    void sendOtp(
            User user,
            OtpChannel channel,
            String otp
    );

}