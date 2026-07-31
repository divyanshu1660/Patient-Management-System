package com.example.analyticsservice.analytics;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.example.analyticsservice.events.PatientCreatedEvent;

class PatientAnalyticsServiceTest {

    @Test
    void recordPatientCreatedTracksMetrics() {
        PatientAnalyticsService service = new PatientAnalyticsService();

        service.recordPatientCreated(new PatientCreatedEvent(
                "event-1",
                "patient.created",
                1L,
                "Aarav Mehta",
                "aarav@example.com",
                32,
                "Mumbai",
                Instant.parse("2026-07-26T08:30:00Z")
        ));
        service.recordPatientCreated(new PatientCreatedEvent(
                "event-2",
                "patient.created",
                2L,
                "Isha Rao",
                "isha@example.com",
                52,
                "Pune",
                Instant.parse("2026-07-26T10:15:00Z")
        ));

        AnalyticsSummary summary = service.snapshot();

        assertThat(summary.totalPatients()).isEqualTo(2);
        assertThat(summary.patientsPerDay()).containsEntry("2026-07-26", 2L);
        assertThat(summary.ageGroups()).containsEntry("18-34", 1L);
        assertThat(summary.ageGroups()).containsEntry("50-64", 1L);
    }
}
