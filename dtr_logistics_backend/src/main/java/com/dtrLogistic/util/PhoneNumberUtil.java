package com.dtrLogistic.util;

public final class PhoneNumberUtil {

    private PhoneNumberUtil() {
    }

    public static String normalizeIndia(
            String phoneNumber
    ) {

        String value =
                phoneNumber
                        .trim()
                        .replaceAll("[\\s()-]", "");

        if (value.startsWith("+91")) {
            value = value.substring(3);
        } else if (value.startsWith("91")
                && value.length() == 12) {
            value = value.substring(2);
        }

        if (!value.matches("[6-9]\\d{9}")) {
            throw new IllegalArgumentException(
                    "Invalid Indian phone number"
            );
        }

        return "+91" + value;
    }
}