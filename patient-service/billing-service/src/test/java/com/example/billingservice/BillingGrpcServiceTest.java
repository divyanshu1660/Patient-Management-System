package com.example.billingservice;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.billingservice.grpc.BillingAccountByPatientIdRequest;
import com.example.billingservice.grpc.BillingAccountRequest;
import com.example.billingservice.grpc.BillingAccountResponse;
import com.example.billingservice.service.BillingAccountService;
import io.grpc.stub.StreamObserver;

@ExtendWith(MockitoExtension.class)
class BillingGrpcServiceTest {

    @Mock
    private BillingAccountService billingAccountService;

    private BillingGrpcService billingGrpcService;

    @BeforeEach
    void setUp() {
        billingGrpcService = new BillingGrpcService(billingAccountService);
    }

    @Test
    void createBillingAccountEmitsResponse() {
        BillingAccountResponse mockResponse = BillingAccountResponse.newBuilder()
                .setBillingAccountId(1001L)
                .setPatientId(12L)
                .setName("Aarav Mehta")
                .setEmail("aarav@example.com")
                .setStatus("CREATED")
                .setCreatedAtMillis(System.currentTimeMillis())
                .build();

        org.mockito.BDDMockito.given(billingAccountService.createAccount(12L, "Aarav Mehta", "aarav@example.com"))
                .willReturn(mockResponse);

        BillingAccountRequest request = BillingAccountRequest.newBuilder()
                .setPatientId(12L)
                .setName("Aarav Mehta")
                .setEmail("aarav@example.com")
                .build();

        AtomicReference<BillingAccountResponse> responseRef = new AtomicReference<>();

        billingGrpcService.createBillingAccount(request, new StreamObserver<>() {
            @Override
            public void onNext(BillingAccountResponse value) {
                responseRef.set(value);
            }

            @Override
            public void onError(Throwable t) {
                throw new AssertionError(t);
            }

            @Override
            public void onCompleted() {
            }
        });

        assertThat(responseRef.get()).isNotNull();
        assertThat(responseRef.get().getPatientId()).isEqualTo(12L);
        assertThat(responseRef.get().getStatus()).isEqualTo("CREATED");
        assertThat(responseRef.get().getName()).isEqualTo("Aarav Mehta");
    }

    @Test
    void getBillingAccountByPatientIdEmitsResponse() {
        BillingAccountResponse mockResponse = BillingAccountResponse.newBuilder()
                .setBillingAccountId(1001L)
                .setPatientId(42L)
                .setName("Aarav Mehta")
                .setEmail("aarav@example.com")
                .setStatus("CREATED")
                .setCreatedAtMillis(System.currentTimeMillis())
                .build();

        org.mockito.BDDMockito.given(billingAccountService.findByPatientId(42L))
                .willReturn(mockResponse);

        BillingAccountByPatientIdRequest request = BillingAccountByPatientIdRequest.newBuilder()
                .setPatientId(42L)
                .build();

        AtomicReference<BillingAccountResponse> responseRef = new AtomicReference<>();
        AtomicReference<Throwable> errorRef = new AtomicReference<>();

        billingGrpcService.getBillingAccountByPatientId(request, new StreamObserver<>() {
            @Override
            public void onNext(BillingAccountResponse value) {
                responseRef.set(value);
            }

            @Override
            public void onError(Throwable t) {
                errorRef.set(t);
            }

            @Override
            public void onCompleted() {
            }
        });

        assertThat(errorRef.get()).isNull();
        assertThat(responseRef.get()).isNotNull();
        assertThat(responseRef.get().getPatientId()).isEqualTo(42L);
        assertThat(responseRef.get().getBillingAccountId()).isEqualTo(1001L);
        assertThat(responseRef.get().getStatus()).isEqualTo("CREATED");
    }

    @Test
    void getBillingAccountByPatientIdEmitsNotFoundWhenAccountMissing() {
        org.mockito.BDDMockito.given(billingAccountService.findByPatientId(999L))
                .willThrow(new com.example.billingservice.service.BillingAccountNotFoundException(
                        "Billing account not found for patient: 999"));

        BillingAccountByPatientIdRequest request = BillingAccountByPatientIdRequest.newBuilder()
                .setPatientId(999L)
                .build();

        AtomicReference<Throwable> errorRef = new AtomicReference<>();

        billingGrpcService.getBillingAccountByPatientId(request, new StreamObserver<>() {
            @Override
            public void onNext(BillingAccountResponse value) {
            }

            @Override
            public void onError(Throwable t) {
                errorRef.set(t);
            }

            @Override
            public void onCompleted() {
            }
        });

        assertThat(errorRef.get()).isNotNull();
        assertThat(errorRef.get()).isInstanceOf(io.grpc.StatusRuntimeException.class);
        assertThat(((io.grpc.StatusRuntimeException) errorRef.get()).getStatus().getCode())
                .isEqualTo(io.grpc.Status.NOT_FOUND.getCode());
    }
}
