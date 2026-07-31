package com.example.apigateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.routes")
public record GatewayProperties(
        String authServiceUrl,
        String patientServiceUrl
) {
}
