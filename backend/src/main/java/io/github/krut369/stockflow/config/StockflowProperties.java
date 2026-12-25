package io.github.krut369.stockflow.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "stockflow")
public record StockflowProperties(Jwt jwt, Cors cors, Seed seed) {

    public record Jwt(String secret, long expirationMinutes) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Seed(String adminEmail, String adminPassword, boolean demoData) {
    }
}
