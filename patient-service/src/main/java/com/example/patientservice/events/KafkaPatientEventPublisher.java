package com.example.patientservice.events;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.example.patientservice.patient.Patient;

@Component
public class KafkaPatientEventPublisher implements PatientEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaPatientEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String patientCreatedTopic;

    public KafkaPatientEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            org.springframework.core.env.Environment environment
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.patientCreatedTopic = environment.getRequiredProperty("app.kafka.patient-created-topic");
    }

    @Override
    public void publishPatientCreated(Patient patient) {
        PatientCreatedEvent event = new PatientCreatedEvent(
                UUID.randomUUID().toString(),
                "patient.created",
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getAge(),
                patient.getAddress(),
                Instant.now()
        );

        String payload = String.join(
                "|",
                event.eventId(),
                event.eventType(),
                String.valueOf(event.patientId()),
                encode(event.name()),
                encode(event.email()),
                String.valueOf(event.age()),
                encode(event.address()),
                String.valueOf(event.occurredAt().toEpochMilli())
        );

        kafkaTemplate.send(patientCreatedTopic, String.valueOf(patient.getId()), payload)
                .whenComplete((result, throwable) -> {
                    if (throwable != null) {
                        log.warn("Failed to publish patient created event for patient {}", patient.getId(), throwable);
                    }
                });
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
