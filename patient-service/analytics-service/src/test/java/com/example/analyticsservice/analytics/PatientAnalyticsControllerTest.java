package com.example.analyticsservice.analytics;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
@AutoConfigureMockMvc
class PatientAnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientAnalyticsService patientAnalyticsService;

    @Test
    void summaryReturnsMetrics() throws Exception {
        given(patientAnalyticsService.snapshot()).willReturn(new AnalyticsSummary(
                3L,
                Map.of("2026-07-26", 3L),
                Map.of("18-34", 2L, "35-49", 1L)
        ));

        mockMvc.perform(get("/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPatients").value(3))
                .andExpect(jsonPath("$['patientsPerDay']['2026-07-26']").value(3))
                .andExpect(jsonPath("$['ageGroups']['18-34']").value(2))
                .andExpect(jsonPath("$['ageGroups']['35-49']").value(1));
    }
}
