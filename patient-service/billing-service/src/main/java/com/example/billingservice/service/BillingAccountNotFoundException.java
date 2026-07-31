package com.example.billingservice.service;

public class BillingAccountNotFoundException extends RuntimeException {

    public BillingAccountNotFoundException(String message) {
        super(message);
    }
}
