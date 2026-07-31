package com.example.patientservice.patient;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.patientservice.billing.BillingClient;
import com.example.patientservice.billing.BillingIntegrationException;
import com.example.patientservice.billing.BillingServiceUnavailableException;
import com.example.patientservice.events.PatientEventPublisher;
import com.example.patientservice.patient.dto.PatientCreateRequest;
import com.example.patientservice.patient.dto.PatientResponse;
import com.example.patientservice.patient.dto.PatientUpdateRequest;
import com.example.patientservice.shared.DuplicateResourceException;
import com.example.patientservice.shared.ResourceNotFoundException;

@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final BillingClient billingClient;
    private final PatientEventPublisher patientEventPublisher;

    public PatientService(
            PatientRepository patientRepository,
            BillingClient billingClient,
            PatientEventPublisher patientEventPublisher
    ) {
        this.patientRepository = patientRepository;
        this.billingClient = billingClient;
        this.patientEventPublisher = patientEventPublisher;
    }

    @Transactional
    public PatientResponse createPatient(PatientCreateRequest request) {
        if (patientRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Patient with email already exists: " + request.email());
        }

        Patient patient = new Patient(
                request.name(),
                request.email(),
                request.age(),
                request.address()
        );

        Patient savedPatient = patientRepository.save(patient);

        String billingStatus = "CREATED";
        try {
            billingClient.createBillingAccount(savedPatient.getId(), savedPatient.getName(), savedPatient.getEmail());
        } catch (BillingServiceUnavailableException | BillingIntegrationException exception) {
            billingStatus = "FAILED";
            log.warn("Billing account creation failed for patient {}: {}", savedPatient.getId(), exception.getMessage());
        }

        patientEventPublisher.publishPatientCreated(savedPatient);
        return new PatientResponse(
                savedPatient.getId(),
                savedPatient.getName(),
                savedPatient.getEmail(),
                savedPatient.getAge(),
                savedPatient.getAddress(),
                billingStatus
        );
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> getPatients() {
        return patientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse getPatient(Long id) {
        return toResponse(findPatient(id));
    }

    @Transactional
    public PatientResponse updatePatient(Long id, PatientUpdateRequest request) {
        Patient patient = findPatient(id);

        patientRepository.findByEmail(request.email())
                .filter(existingPatient -> !Objects.equals(existingPatient.getId(), id))
                .ifPresent(existingPatient -> {
                    throw new DuplicateResourceException("Patient with email already exists: " + request.email());
                });

        patient.setName(request.name());
        patient.setEmail(request.email());
        patient.setAge(request.age());
        patient.setAddress(request.address());

        return toResponse(patient);
    }

    @Transactional
    public void deletePatient(Long id) {
        Patient patient = findPatient(id);
        patientRepository.delete(patient);
    }

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getAge(),
                patient.getAddress(),
                "N/A"
        );
    }
}
