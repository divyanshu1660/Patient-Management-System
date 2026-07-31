package com.example.analyticsservice.analytics;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.analyticsservice.events.PatientCreatedEvent;

@Component
public class PatientCreatedEventListener {

    private static final Logger log = LoggerFactory.getLogger(PatientCreatedEventListener.class);

    private final PatientAnalyticsService patientAnalyticsService;

    public PatientCreatedEventListener(PatientAnalyticsService patientAnalyticsService) {
        this.patientAnalyticsService = patientAnalyticsService;
    }

    @KafkaListener(topics = "${app.kafka.patient-created-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(String payload) {
        try {
            String[] parts = payload.split("\\|", 8);
            if (parts.length != 8) {
                throw new IllegalArgumentException("Unexpected patient event payload");
            }

            PatientCreatedEvent event = new PatientCreatedEvent(
                    parts[0],
                    parts[1],
                    Long.parseLong(parts[2]),
                    decode(parts[3]),
                    decode(parts[4]),
                    Integer.parseInt(parts[5]),
                    decode(parts[6]),
                    Instant.ofEpochMilli(Long.parseLong(parts[7]))
            );
            patientAnalyticsService.recordPatientCreated(event);
        } catch (Exception exception) {
            log.warn("Failed to process patient created event payload", exception);
        }
    }

    private String decode(String value) {
        return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
