package com.example.billingservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.billingservice.grpc.BillingAccountResponse;

@ExtendWith(MockitoExtension.class)
class BillingAccountServiceTest {

    @Mock
    private BillingAccountRepository billingAccountRepository;

    private BillingAccountService billingAccountService;

    @BeforeEach
    void setUp() {
        billingAccountService = new BillingAccountService(billingAccountRepository);
    }

    @Test
    void createAccountPersistsAndReturnsResponse() {
        BillingAccount savedAccount = new BillingAccount(42L, "Aarav Mehta", "aarav@example.com", "CREATED", Instant.now());
        ReflectionTestUtils.setField(savedAccount, "id", 1001L);
        given(billingAccountRepository.save(any(BillingAccount.class))).willReturn(savedAccount);

        BillingAccountResponse response = billingAccountService.createAccount(42L, "Aarav Mehta", "aarav@example.com");

        assertThat(response.getBillingAccountId()).isEqualTo(1001L);
        assertThat(response.getPatientId()).isEqualTo(42L);
        assertThat(response.getName()).isEqualTo("Aarav Mehta");
        assertThat(response.getEmail()).isEqualTo("aarav@example.com");
        assertThat(response.getStatus()).isEqualTo("CREATED");
        assertThat(response.getCreatedAtMillis()).isGreaterThan(0);
        verify(billingAccountRepository).save(any(BillingAccount.class));
    }

    @Test
    void findByPatientIdReturnsPersistedAccount() {
        BillingAccount mockAccount = new BillingAccount(99L, "Isha Rao", "isha@example.com", "CREATED", Instant.now());
        ReflectionTestUtils.setField(mockAccount, "id", 1002L);
        given(billingAccountRepository.findByPatientId(99L)).willReturn(java.util.Optional.of(mockAccount));

        BillingAccountResponse response = billingAccountService.findByPatientId(99L);

        assertThat(response.getBillingAccountId()).isEqualTo(1002L);
        assertThat(response.getPatientId()).isEqualTo(99L);
        assertThat(response.getName()).isEqualTo("Isha Rao");
        assertThat(response.getEmail()).isEqualTo("isha@example.com");
        assertThat(response.getStatus()).isEqualTo("CREATED");
    }

    @Test
    void findByPatientIdThrowsWhenAccountNotFound() {
        given(billingAccountRepository.findByPatientId(999L)).willReturn(java.util.Optional.empty());

        assertThrows(BillingAccountNotFoundException.class,
                () -> billingAccountService.findByPatientId(999L));
    }
}
