package com.school.integration;

import com.school.auth.AuthResponse;
import com.school.auth.LoginRequest;
import com.school.common.dto.ApiResponse;
import org.junit.jupiter.api.condition.DisabledIf;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-End Live Integration Test:
 * Tests the complete authentication and querying lifecycle against the application context.
 */
@DisabledIf("integrationDisabled")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FullFlowLiveIntegrationTest {

    static boolean integrationDisabled() {
        return !"true".equals(System.getProperty("sms.integration.enabled"));
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Full Flow: Login as Developer -> Get Profile -> Get Dashboard Stats")
    void testAuthAndFullFlowLifecycle() {
        String baseUrl = "http://localhost:" + port;

        // 1. Login with Developer credentials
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

        // 2. Query Dashboard Summary using Bearer token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(loginData.getAccessToken());
        HttpEntity<?> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<ApiResponse<Map<String, Object>>> statsResp = restTemplate.exchange(
                baseUrl + "/api/dashboard/summary",
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, statsResp.getStatusCode());
        assertNotNull(statsResp.getBody());
        assertTrue(statsResp.getBody().isSuccess());
        assertNotNull(statsResp.getBody().getData());

        // 3. Query Developer System Health
        ResponseEntity<ApiResponse<Object>> healthResp = restTemplate.exchange(
                baseUrl + "/api/developer/health",
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, healthResp.getStatusCode());
        assertNotNull(healthResp.getBody());
        assertTrue(healthResp.getBody().isSuccess());
    }
}
