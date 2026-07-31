package com.example.analyticsservice.analytics;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientCreatedEventListenerTest {

    @Mock
    private PatientAnalyticsService patientAnalyticsService;

    @Test
    void onMessageDeserializesAndRecordsEvent() throws Exception {
        PatientCreatedEventListener listener = new PatientCreatedEventListener(patientAnalyticsService);
        String payload = String.join(
                "|",
                "event-1",
                "patient.created",
                "1",
                encode("Aarav Mehta"),
                encode("aarav@example.com"),
                "32",
                encode("Mumbai"),
                String.valueOf(Instant.parse("2026-07-26T08:30:00Z").toEpochMilli())
        );

        listener.onMessage(payload);

        verify(patientAnalyticsService).recordPatientCreated(any(com.example.analyticsservice.events.PatientCreatedEvent.class));
    }

    private String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
