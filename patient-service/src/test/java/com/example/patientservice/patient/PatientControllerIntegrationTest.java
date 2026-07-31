package com.example.patientservice.patient;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.patientservice.billing.BillingClient;
import com.example.patientservice.billing.BillingServiceUnavailableException;
import com.example.patientservice.events.PatientEventPublisher;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @MockitoBean
    private BillingClient billingClient;

    @MockitoBean
    private PatientEventPublisher patientEventPublisher;

    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
    }

    @Test
    void createPatientReturnsCreatedPatient() throws Exception {
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Mehta",
                                  "email": "aarav@example.com",
                                  "age": 32,
                                  "address": "Mumbai"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aarav Mehta"))
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.age").value(32))
                .andExpect(jsonPath("$.address").value("Mumbai"))
                .andExpect(jsonPath("$.billingStatus").value("CREATED"));
    }

    @Test
    void createPatientWhenBillingIsDownReturnsCreatedWithFailedBillingStatus() throws Exception {
        org.mockito.BDDMockito.given(billingClient.createBillingAccount(
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString()
        )).willThrow(new BillingServiceUnavailableException("Billing service is unavailable", new RuntimeException("down")));

        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Mehta",
                                  "email": "aarav@example.com",
                                  "age": 32,
                                  "address": "Mumbai"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aarav Mehta"))
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.billingStatus").value("FAILED"))
                .andExpect(jsonPath("$.path").doesNotExist());

        org.assertj.core.api.Assertions.assertThat(patientRepository.count()).isEqualTo(1);
    }

    @Test
    void createPatientWithDuplicateEmailReturnsConflict() throws Exception {
        patientRepository.save(new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai"));

        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav Mehta",
                                  "email": "aarav@example.com",
                                  "age": 32,
                                  "address": "Mumbai"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("Patient with email already exists")))
                .andExpect(jsonPath("$.path").value("/patients"));
    }

    @Test
    void getMissingPatientReturnsNotFound() throws Exception {
        mockMvc.perform(get("/patients/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Patient not found with id: 999"))
                .andExpect(jsonPath("$.path").value("/patients/999"));
    }

    @Test
    void updatePatientReturnsUpdatedPatient() throws Exception {
        Patient patient = patientRepository.save(
                new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai")
        );

        mockMvc.perform(put("/patients/{id}", patient.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Isha Rao",
                                  "email": "isha@example.com",
                                  "age": 28,
                                  "address": "Pune"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(patient.getId()))
                .andExpect(jsonPath("$.name").value("Isha Rao"))
                .andExpect(jsonPath("$.email").value("isha@example.com"))
                .andExpect(jsonPath("$.age").value(28))
                .andExpect(jsonPath("$.address").value("Pune"));
    }

    @Test
    void deletePatientReturnsNoContentAndRemovesPatient() throws Exception {
        Patient patient = patientRepository.save(
                new Patient("Aarav Mehta", "aarav@example.com", 32, "Mumbai")
        );

        mockMvc.perform(delete("/patients/{id}", patient.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/patients/{id}", patient.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void createPatientWithInvalidRequestReturnsValidationErrors() throws Exception {
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "age": -1,
                                  "address": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").value("Name is required"))
                .andExpect(jsonPath("$.validationErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.validationErrors.age").value("Age cannot be negative"))
                .andExpect(jsonPath("$.validationErrors.address").value("Address is required"));
    }
}
