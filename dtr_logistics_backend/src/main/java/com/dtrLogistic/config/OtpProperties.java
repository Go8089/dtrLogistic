
package com.dtrLogistic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "otp")
public class OtpProperties {

    private int expirationSeconds = 60;

    private int maxAttempts = 5;

    private int maxResends = 3;

    private int resendWindowMinutes = 30;

    private int length = 6;

    public int getExpirationSeconds() {
        return expirationSeconds;
    }

    public void setExpirationSeconds(int expirationSeconds) {
        this.expirationSeconds = expirationSeconds;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public int getMaxResends() {
        return maxResends;
    }

    public void setMaxResends(int maxResends) {
        this.maxResends = maxResends;
    }

    public int getResendWindowMinutes() {
        return resendWindowMinutes;
    }

    public void setResendWindowMinutes(int resendWindowMinutes) {
        this.resendWindowMinutes = resendWindowMinutes;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }
}