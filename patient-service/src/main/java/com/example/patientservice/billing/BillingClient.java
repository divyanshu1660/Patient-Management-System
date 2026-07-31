package com.example.patientservice.billing;

import java.util.concurrent.TimeUnit;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.stereotype.Component;

import com.example.patientservice.billing.grpc.BillingAccountRequest;
import com.example.patientservice.billing.grpc.BillingAccountResponse;
import com.example.patientservice.billing.grpc.BillingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

@Component
public class BillingClient {

    private static final int BILLING_DEADLINE_SECONDS = 3;

    private final BillingServiceGrpc.BillingServiceBlockingStub billingStub;

    public BillingClient() {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(
                        System.getenv().getOrDefault("BILLING_SERVICE_HOST", "localhost"),
                        Integer.parseInt(System.getenv().getOrDefault("BILLING_SERVICE_PORT", "9090"))
                )
                .usePlaintext()
                .build();
        this.billingStub = BillingServiceGrpc.newBlockingStub(channel);
    }

    BillingClient(BillingServiceGrpc.BillingServiceBlockingStub billingStub) {
        this.billingStub = billingStub;
    }

    public BillingAccountResponse createBillingAccount(long patientId, String name, String email) {
        BillingAccountRequest request = BillingAccountRequest.newBuilder()
                .setPatientId(patientId)
                .setName(name)
                .setEmail(email)
                .build();
        try {
            return billingStub
                    .withDeadlineAfter(BILLING_DEADLINE_SECONDS, TimeUnit.SECONDS)
                    .createBillingAccount(request);
        } catch (StatusRuntimeException exception) {
            Status.Code statusCode = exception.getStatus().getCode();
            if (statusCode == Status.Code.UNAVAILABLE || statusCode == Status.Code.DEADLINE_EXCEEDED) {
                throw new BillingServiceUnavailableException("Billing service is unavailable", exception);
            }
            throw new BillingIntegrationException(
                    "Billing request failed: " + exception.getStatus().getDescription(),
                    exception
            );
        }
    }
}
