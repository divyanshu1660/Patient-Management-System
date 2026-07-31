package com.example.billingservice.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billingservice.grpc.BillingAccountResponse;

@Service
public class BillingAccountService {

    private final BillingAccountRepository billingAccountRepository;

    public BillingAccountService(BillingAccountRepository billingAccountRepository) {
        this.billingAccountRepository = billingAccountRepository;
    }

    @Transactional
    public BillingAccountResponse createAccount(long patientId, String name, String email) {
        BillingAccount account = new BillingAccount(
                patientId,
                name,
                email,
                "CREATED",
                Instant.now()
        );
        BillingAccount saved = billingAccountRepository.save(account);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BillingAccountResponse findByPatientId(long patientId) {
        BillingAccount account = billingAccountRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BillingAccountNotFoundException(
                        "Billing account not found for patient: " + patientId));
        return toResponse(account);
    }

    private BillingAccountResponse toResponse(BillingAccount account) {
        return BillingAccountResponse.newBuilder()
                .setBillingAccountId(account.getId())
                .setPatientId(account.getPatientId())
                .setName(account.getName())
                .setEmail(account.getEmail())
                .setStatus(account.getStatus())
                .setCreatedAtMillis(account.getCreatedAt().toEpochMilli())
                .build();
    }
}
