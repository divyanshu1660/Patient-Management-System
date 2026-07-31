package com.example.billingservice.config;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.billingservice.BillingGrpcService;

@Configuration
public class GrpcServerConfig {

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    Server grpcServer(BillingProperties properties, BillingGrpcService billingGrpcService) {
        return ServerBuilder.forPort(properties.port())
                .addService(billingGrpcService)
                .build();
    }

    @Bean
    ApplicationRunner grpcServerAwaiter(Server grpcServer) {
        return args -> grpcServer.awaitTermination();
    }
}
