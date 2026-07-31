package com.example.patientservice.patient.dto;

public record PatientResponse(
        Long id,
        String name,
        String email,
        Integer age,
        String address,
        String billingStatus
) {
}
