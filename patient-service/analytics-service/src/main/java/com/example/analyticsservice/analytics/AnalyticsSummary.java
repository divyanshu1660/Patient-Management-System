package com.example.analyticsservice.analytics;

import java.util.Map;

public record AnalyticsSummary(
        long totalPatients,
        Map<String, Long> patientsPerDay,
        Map<String, Long> ageGroups
) {
}
