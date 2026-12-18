package com.hirofan.platform.common.security.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "hirofan.jwt")
public class JwtProperties {

    private String secret = "hirofan-platform-default-secret-key-must-be-at-least-32-characters-long";
    private long expireMinutes = 1440;
    private String header = "Authorization";
    private String prefix = "Bearer ";

    public long getExpireMillis() {
        return expireMinutes * 60 * 1000;
    }
}