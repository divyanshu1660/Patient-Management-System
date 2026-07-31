package com.example.billingservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Service;

import com.example.billingservice.grpc.BillingAccountByPatientIdRequest;
import com.example.billingservice.grpc.BillingAccountRequest;
import com.example.billingservice.grpc.BillingAccountResponse;
import com.example.billingservice.grpc.BillingServiceGrpc;
import com.example.billingservice.service.BillingAccountNotFoundException;
import com.example.billingservice.service.BillingAccountService;

@Service
public class BillingGrpcService extends BillingServiceGrpc.BillingServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);

    private final BillingAccountService billingAccountService;

    public BillingGrpcService(BillingAccountService billingAccountService) {
        this.billingAccountService = billingAccountService;
    }

    @Override
    public void createBillingAccount(
            BillingAccountRequest request,
            StreamObserver<BillingAccountResponse> responseObserver
    ) {
        BillingAccountResponse response = billingAccountService.createAccount(
                request.getPatientId(),
                request.getName(),
                request.getEmail()
        );
        log.info("Created billing account {} for patient {}", response.getBillingAccountId(), response.getPatientId());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getBillingAccountByPatientId(
            BillingAccountByPatientIdRequest request,
            StreamObserver<BillingAccountResponse> responseObserver
    ) {
        try {
            BillingAccountResponse response = billingAccountService.findByPatientId(request.getPatientId());
            log.info("Retrieved billing account {} for patient {}", response.getBillingAccountId(), response.getPatientId());
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (BillingAccountNotFoundException exception) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(exception.getMessage())
                    .withCause(exception)
                    .asRuntimeException());
        }
    }
}
