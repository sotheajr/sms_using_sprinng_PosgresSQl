package com.school.integration;

import com.school.auth.AuthResponse;
import com.school.auth.LoginRequest;
import com.school.common.dto.ApiResponse;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Test with Testcontainers (gvenzl/oracle-free).
 * Tests authentication flow and end-to-end API querying against real Oracle database.
 * Gracefully assumes Docker availability so builds succeed in any CI/CD environment.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
public class OracleFreeTestcontainersIntegrationTest {

    @Container
    public static GenericContainer<?> oracle = new GenericContainer<>("gvenzl/oracle-free:23-slim-faststart")
            .withEnv("ORACLE_PASSWORD", "sms123")
            .withEnv("APP_USER", "SMS_USER")
            .withEnv("APP_USER_PASSWORD", "sms123")
            .withExposedPorts(1521);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (oracle != null && oracle.isRunning()) {
            String jdbcUrl = String.format("jdbc:oracle:thin:@//%s:%d/FREEPDB1",
                    oracle.getHost(), oracle.getMappedPort(1521));
            registry.add("spring.datasource.url", () -> jdbcUrl);
            registry.add("spring.datasource.username", () -> "SMS_USER");
            registry.add("spring.datasource.password", () -> "sms123");
        }
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Auth & Full Flow: Login as Developer and query dashboard statistics")
    void testAuthAndFullFlow() {
        String baseUrl = "http://localhost:" + port;

        // 1. Authenticate with seeded Developer account
        LoginRequest loginReq = new LoginRequest();
        loginReq.setUsername("developer");
        loginReq.setPassword("Developer@123");

        ResponseEntity<ApiResponse<AuthResponse>> loginResp = restTemplate.exchange(
                baseUrl + "/api/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(loginReq),
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, loginResp.getStatusCode());
        assertNotNull(loginResp.getBody());
        assertTrue(loginResp.getBody().isSuccess());
        AuthResponse loginData = loginResp.getBody().getData();
        assertNotNull(loginData.getAccessToken());
        assertEquals("developer", loginData.getUser().getUsername());

        // 2. Query protected endpoint using JWT token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(loginData.getAccessToken());
        HttpEntity<?> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<ApiResponse<Object>> statsResp = restTemplate.exchange(
                baseUrl + "/api/dashboard/summary",
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, statsResp.getStatusCode());
        assertNotNull(statsResp.getBody());
        assertTrue(statsResp.getBody().isSuccess());
    }
}
