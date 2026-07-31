package com.example.billingservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "billing.grpc")
public record BillingProperties(
        int port
) {
}
