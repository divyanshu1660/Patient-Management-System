package com.example.apigateway;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@SpringBootTest
@AutoConfigureMockMvc
class ApiGatewayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestTemplate restTemplate;

    private String jwtToken;

    @BeforeEach
    void setUp() throws Exception {
        String secret = "bXktcGF0aWVudC1tYW5hZ2VtZW50LXNlY3JldC1rZXktMzItYnl0ZXMhIQ==";
        byte[] secretBytes = Base64.getDecoder().decode(secret);
        JWSSigner signer = new MACSigner(secretBytes);
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.HS256).build();
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .issuer("patient-management-system")
                .subject("aarav@example.com")
                .claim("name", "Aarav Mehta")
                .claim("roles", List.of("USER"))
                .build();
        SignedJWT signedJWT = new SignedJWT(header, claimsSet);
        signedJWT.sign(signer);
        jwtToken = signedJWT.serialize();
    }

    @Test
    void registerEndpointIsAccessibleWithoutAuth() throws Exception {
        ResponseEntity<byte[]> mockResponse = ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"userId\":1,\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"tokenType\":\"Bearer\",\"accessToken\":\"token-123\"}".getBytes());

        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willReturn(mockResponse);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Aarav Mehta"))
                .andExpect(jsonPath("$.email").value("aarav@example.com"));
    }

    @Test
    void loginEndpointIsAccessibleWithoutAuth() throws Exception {
        ResponseEntity<byte[]> mockResponse = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"userId\":1,\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"tokenType\":\"Bearer\",\"accessToken\":\"token-123\"}".getBytes());

        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willReturn(mockResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"aarav@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token-123"));
    }

    @Test
    void patientEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createPatientEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"age\":32,\"address\":\"Mumbai\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patientEndpointsWorkWithValidJwt() throws Exception {
        ResponseEntity<byte[]> mockResponse = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body("[{\"id\":1,\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"age\":32,\"address\":\"Mumbai\",\"billingStatus\":\"CREATED\"}]".getBytes());

        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willReturn(mockResponse);

        mockMvc.perform(get("/patients")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Aarav Mehta"))
                .andExpect(jsonPath("$[0].billingStatus").value("CREATED"));
    }

    @Test
    void createPatientWithValidJwtProxiesToPatientService() throws Exception {
        ResponseEntity<byte[]> mockResponse = ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"id\":1,\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"age\":32,\"address\":\"Mumbai\",\"billingStatus\":\"CREATED\"}".getBytes());

        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willReturn(mockResponse);

        mockMvc.perform(post("/patients")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aarav Mehta\",\"email\":\"aarav@example.com\",\"age\":32,\"address\":\"Mumbai\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.billingStatus").value("CREATED"));
    }

    @Test
    void upstreamServiceErrorIsForwarded() throws Exception {
        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND, "Patient not found"));

        mockMvc.perform(get("/patients/999")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void upstreamServiceUnavailableReturns502() throws Exception {
        given(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                eq(byte[].class)
        )).willThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(get("/patients")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isBadGateway());
    }
}
