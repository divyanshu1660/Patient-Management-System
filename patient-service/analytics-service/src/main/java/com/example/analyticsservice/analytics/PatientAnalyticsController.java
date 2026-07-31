package com.example.analyticsservice.analytics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class PatientAnalyticsController {

    private final PatientAnalyticsService patientAnalyticsService;

    public PatientAnalyticsController(PatientAnalyticsService patientAnalyticsService) {
        this.patientAnalyticsService = patientAnalyticsService;
    }

    @GetMapping("/summary")
    public AnalyticsSummary summary() {
        return patientAnalyticsService.snapshot();
    }
}
