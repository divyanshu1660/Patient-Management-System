package com.example.patientservice.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.patientservice.billing.BillingClient;
import com.example.patientservice.billing.grpc.BillingAccountResponse;
import com.example.patientservice.events.PatientEventPublisher;
import com.example.patientservice.patient.dto.PatientCreateRequest;

@ExtendWith(MockitoExtension.class)
class PatientServiceGrpcTest {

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
    void createPatientCallsBillingService() {
        Patient patient = new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai");
        given(patientRepository.existsByEmail("aarav@example.com")).willReturn(false);
        given(patientRepository.save(any(Patient.class))).willAnswer(invocation -> {
            Patient p = invocation.getArgument(0);
            Patient saved = new Patient(p.getName(), p.getEmail(), p.getAge(), p.getAddress());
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

        var response = patientService.createPatient(new PatientCreateRequest("Aarav Mehta", "aarav@example.com", 32, "Mumbai"));

        verify(billingClient).createBillingAccount(1L, "Aarav Mehta", "aarav@example.com");
        verify(patientEventPublisher).publishPatientCreated(org.mockito.ArgumentMatchers.any(Patient.class));
        assertThat(response.email()).isEqualTo("aarav@example.com");
        assertThat(response.billingStatus()).isEqualTo("CREATED");
    }
}
