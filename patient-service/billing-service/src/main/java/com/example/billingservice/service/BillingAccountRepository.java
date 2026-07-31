package com.example.billingservice.service;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingAccountRepository extends JpaRepository<BillingAccount, Long> {

    Optional<BillingAccount> findByPatientId(Long patientId);
}
