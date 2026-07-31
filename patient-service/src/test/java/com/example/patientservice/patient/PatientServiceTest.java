package com.example.patientservice.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.patientservice.billing.BillingClient;
import com.example.patientservice.billing.grpc.BillingAccountResponse;
import com.example.patientservice.events.PatientEventPublisher;
import com.example.patientservice.patient.dto.PatientCreateRequest;
import com.example.patientservice.patient.dto.PatientResponse;
import com.example.patientservice.patient.dto.PatientUpdateRequest;
import com.example.patientservice.billing.BillingServiceUnavailableException;
import com.example.patientservice.shared.DuplicateResourceException;
import com.example.patientservice.shared.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private BillingClient billingClient;

    @Mock
    private PatientEventPublisher patientEventPublisher;

    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientService = new PatientService(patientRepository, billingClient, patientEventPublisher);
    }

    @Test
    void createPatientPersistsAndReturnsResponse() {
        PatientCreateRequest request = new PatientCreateRequest("Aarav Mehta", "aarav@example.com", 32, "Mumbai");
        given(patientRepository.existsByEmail("aarav@example.com")).willReturn(false);
        given(patientRepository.save(any(Patient.class))).willAnswer(invocation -> {
            Patient patient = invocation.getArgument(0);
            Patient saved = new Patient(patient.getName(), patient.getEmail(), patient.getAge(), patient.getAddress());
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });
        given(billingClient.createBillingAccount(anyLong(), anyString(), anyString())).willReturn(
                BillingAccountResponse.newBuilder()
                        .setBillingAccountId(1001L)
                        .setPatientId(1L)
                        .setStatus("CREATED")
                        .build()
        );

        PatientResponse response = patientService.createPatient(request);

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("aarav@example.com");
        verify(billingClient).createBillingAccount(1L, "Aarav Mehta", "aarav@example.com");
        verify(patientEventPublisher).publishPatientCreated(any(Patient.class));
        assertThat(response.email()).isEqualTo("aarav@example.com");
        assertThat(response.name()).isEqualTo("Aarav Mehta");
        assertThat(response.billingStatus()).isEqualTo("CREATED");
    }

    @Test
    void createPatientContinuesWhenBillingIsDown() {
        PatientCreateRequest request = new PatientCreateRequest("Aarav Mehta", "aarav@example.com", 32, "Mumbai");
        given(patientRepository.existsByEmail("aarav@example.com")).willReturn(false);
        given(patientRepository.save(any(Patient.class))).willAnswer(invocation -> {
            Patient patient = invocation.getArgument(0);
            Patient saved = new Patient(patient.getName(), patient.getEmail(), patient.getAge(), patient.getAddress());
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });
        given(billingClient.createBillingAccount(anyLong(), anyString(), anyString()))
                .willThrow(new BillingServiceUnavailableException("Billing service is unavailable", new RuntimeException("down")));

        PatientResponse response = patientService.createPatient(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("aarav@example.com");
        assertThat(response.billingStatus()).isEqualTo("FAILED");
        verify(patientEventPublisher).publishPatientCreated(any(Patient.class));
    }

    @Test
    void createPatientRejectsDuplicateEmail() {
        given(patientRepository.existsByEmail("aarav@example.com")).willReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> patientService.createPatient(new PatientCreateRequest("Aarav Mehta", "aarav@example.com", 32, "Mumbai")));
    }

    @Test
    void getPatientThrowsWhenMissing() {
        given(patientRepository.findById(42L)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.getPatient(42L));
    }

    @Test
    void getPatientsReturnsMappedResponses() {
        given(patientRepository.findAll()).willReturn(List.of(
                new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai"),
                new Patient("Isha Rao", "isha@example.com", 28, "Pune")
        ));

        List<PatientResponse> responses = patientService.getPatients();

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).email()).isEqualTo("aarav@example.com");
    }

    @Test
    void updatePatientThrowsWhenEmailBelongsToAnotherPatient() {
        Patient patient = new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai");
        given(patientRepository.findById(1L)).willReturn(Optional.of(patient));
        Patient existing = new Patient("Other", "other@example.com", 40, "Delhi");
        existing.setEmail("other@example.com");
        given(patientRepository.findByEmail("other@example.com")).willReturn(Optional.of(existing));

        assertThrows(DuplicateResourceException.class,
                () -> patientService.updatePatient(1L, new PatientUpdateRequest("Aarav Mehta", "other@example.com", 33, "Pune")));
    }

    @Test
    void deletePatientDeletesExistingRecord() {
        Patient patient = new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai");
        given(patientRepository.findById(1L)).willReturn(Optional.of(patient));

        patientService.deletePatient(1L);

        verify(patientRepository).delete(patient);
    }
}
