package com.gimnasio.fit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProperties {

    @Value("${app.security.jwt.secret}")
    private String secret;

    @Value("${app.security.jwt.access-expiration-seconds}")
    private Long accessExpirationSeconds;

    @Value("${app.security.jwt.refresh-expiration-seconds}")
    private Long refreshExpirationSeconds;

    public String getSecret() {
        return secret;
    }

    public Long getAccessExpirationSeconds() {
        return accessExpirationSeconds;
    }

    public Long getRefreshExpirationSeconds() {
        return refreshExpirationSeconds;
    }
}