package dev.expensesplitter.auth;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, String issuer, Duration accessTtl, Duration refreshTtl) {

    @Override
    public String toString() {
        return "JwtProperties[issuer=" + issuer + "]";
    }
}
