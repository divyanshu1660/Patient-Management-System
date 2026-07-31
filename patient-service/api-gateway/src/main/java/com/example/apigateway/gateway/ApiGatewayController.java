package com.example.apigateway.gateway;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.example.apigateway.config.GatewayProperties;

@RestController
@RequestMapping
public class ApiGatewayController {

    private final RestTemplate restTemplate;
    private final GatewayProperties gatewayProperties;

    public ApiGatewayController(RestTemplate restTemplate, GatewayProperties gatewayProperties) {
        this.restTemplate = restTemplate;
        this.gatewayProperties = gatewayProperties;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<byte[]> register(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxy(HttpMethod.POST, gatewayProperties.authServiceUrl() + "/auth/register", request, body);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<byte[]> login(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxy(HttpMethod.POST, gatewayProperties.authServiceUrl() + "/auth/login", request, body);
    }

    @GetMapping("/patients")
    public ResponseEntity<byte[]> listPatients(HttpServletRequest request) {
        return proxy(HttpMethod.GET, gatewayProperties.patientServiceUrl() + "/patients", request, null);
    }

    @PostMapping("/patients")
    public ResponseEntity<byte[]> createPatient(HttpServletRequest request, @RequestBody(required = false) byte[] body) {
        return proxy(HttpMethod.POST, gatewayProperties.patientServiceUrl() + "/patients", request, body);
    }

    @GetMapping("/patients/{id}")
    public ResponseEntity<byte[]> getPatient(HttpServletRequest request, @PathVariable Long id) {
        return proxy(HttpMethod.GET, gatewayProperties.patientServiceUrl() + "/patients/" + id, request, null);
    }

    @PutMapping("/patients/{id}")
    public ResponseEntity<byte[]> updatePatient(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody(required = false) byte[] body
    ) {
        return proxy(HttpMethod.PUT, gatewayProperties.patientServiceUrl() + "/patients/" + id, request, body);
    }

    @DeleteMapping("/patients/{id}")
    public ResponseEntity<byte[]> deletePatient(HttpServletRequest request, @PathVariable Long id) {
        return proxy(HttpMethod.DELETE, gatewayProperties.patientServiceUrl() + "/patients/" + id, request, null);
    }

    private ResponseEntity<byte[]> proxy(
            HttpMethod method,
            String targetUrl,
            HttpServletRequest request,
            byte[] body
    ) {
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if ("host".equalsIgnoreCase(headerName) || "content-length".equalsIgnoreCase(headerName)) {
                continue;
            }
            headers.put(headerName, Collections.list(request.getHeaders(headerName)));
        }

        byte[] requestBody = body == null ? new byte[0] : body;
        if (headers.getContentType() == null && requestBody.length > 0) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }

        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    targetUrl,
                    method,
                    new HttpEntity<>(requestBody, headers),
                    byte[].class
            );
            return ResponseEntity.status(response.getStatusCode())
                    .headers(filterHeaders(response.getHeaders()))
                    .body(response.getBody());
        } catch (HttpStatusCodeException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .headers(filterHeaders(exception.getResponseHeaders()))
                    .body(exception.getResponseBodyAsByteArray());
        } catch (ResourceAccessException exception) {
            return ResponseEntity.status(502).body(
                    ("{\"message\":\"Upstream service unavailable\"}").getBytes()
            );
        }
    }

    private HttpHeaders filterHeaders(HttpHeaders headers) {
        HttpHeaders filtered = new HttpHeaders();
        if (headers == null) {
            return filtered;
        }

        headers.forEach((name, values) -> {
            if (!"transfer-encoding".equalsIgnoreCase(name)
                    && !"connection".equalsIgnoreCase(name)
                    && !"keep-alive".equalsIgnoreCase(name)
                    && !"proxy-authenticate".equalsIgnoreCase(name)
                    && !"proxy-authorization".equalsIgnoreCase(name)
                    && !"te".equalsIgnoreCase(name)
                    && !"trailers".equalsIgnoreCase(name)
                    && !"upgrade".equalsIgnoreCase(name)
                    && !"content-length".equalsIgnoreCase(name)) {
                filtered.put(name, values);
            }
        });
        return filtered;
    }
}
