package com.example.analyticsservice.analytics;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.example.analyticsservice.events.PatientCreatedEvent;

@Service
public class PatientAnalyticsService {

    private final AtomicLong totalPatients = new AtomicLong();
    private final Map<String, AtomicLong> patientsPerDay = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> ageGroups = new ConcurrentHashMap<>();

    public void recordPatientCreated(PatientCreatedEvent event) {
        totalPatients.incrementAndGet();

        String day = event.occurredAt().atZone(ZoneOffset.UTC).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        patientsPerDay.computeIfAbsent(day, ignored -> new AtomicLong()).incrementAndGet();
        ageGroups.computeIfAbsent(ageGroup(event.age()), ignored -> new AtomicLong()).incrementAndGet();
    }

    public AnalyticsSummary snapshot() {
        Map<String, Long> perDay = new LinkedHashMap<>();
        patientsPerDay.keySet().stream()
                .sorted()
                .forEach(day -> perDay.put(day, patientsPerDay.get(day).get()));

        Map<String, Long> groups = new LinkedHashMap<>();
        ageGroups.keySet().stream()
                .sorted()
                .forEach(group -> groups.put(group, ageGroups.get(group).get()));

        return new AnalyticsSummary(totalPatients.get(), perDay, groups);
    }

    private String ageGroup(Integer age) {
        if (age == null) {
            return "unknown";
        }
        if (age < 18) {
            return "0-17";
        }
        if (age < 35) {
            return "18-34";
        }
        if (age < 50) {
            return "35-49";
        }
        if (age < 65) {
            return "50-64";
        }
        return "65+";
    }
}
