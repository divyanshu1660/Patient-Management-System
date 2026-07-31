package com.example.patientservice.billing;

public class BillingServiceUnavailableException extends RuntimeException {

    public BillingServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
