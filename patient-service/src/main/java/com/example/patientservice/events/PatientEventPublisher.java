package com.example.patientservice.events;

import com.example.patientservice.patient.Patient;

public interface PatientEventPublisher {

    void publishPatientCreated(Patient patient);
}
