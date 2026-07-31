package com.example.patientservice.billing;

public class BillingIntegrationException extends RuntimeException {

    public BillingIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
