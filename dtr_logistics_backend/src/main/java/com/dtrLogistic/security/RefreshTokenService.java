
package com.dtrLogistic.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public String generateTokenId() {

        return UUID.randomUUID().toString();
    }

    public String generateSecret() {

        byte[] bytes = new byte[64];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    public String hash(String secret) {

        return encoder.encode(secret);
    }

    public boolean matches(
            String secret,
            String hash
    ) {

        return encoder.matches(
                secret,
                hash
        );
    }
}