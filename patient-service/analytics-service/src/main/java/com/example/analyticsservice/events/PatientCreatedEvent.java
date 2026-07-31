package com.example.analyticsservice.events;

import java.time.Instant;

public record PatientCreatedEvent(
        String eventId,
        String eventType,
        Long patientId,
        String name,
        String email,
        Integer age,
        String address,
        Instant occurredAt
) {
}
