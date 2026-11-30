package com.school.security;

import com.school.common.config.SecurityConfig;
import com.school.common.dto.PageResponse;
import com.school.common.security.CustomUserDetailsService;
import com.school.common.security.JwtAuthenticationFilter;
import com.school.common.security.JwtTokenProvider;
import com.school.developer.DeveloperController;
import com.school.developer.DeveloperService;
import com.school.developer.SystemHealthDto;
import com.school.finance.InvoiceController;
import com.school.finance.InvoiceService;
import com.school.score.ScoreController;
import com.school.score.ScoreService;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Role Matrix Security Tests:
 * Validates endpoint authorization per role (Endpoint x Role).
 * Proves that unauthorized roles receive HTTP 403 Forbidden.
 */
@WebMvcTest(controllers = {DeveloperController.class, InvoiceController.class, ScoreController.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class RoleSecurityMatrixTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeveloperService developerService;

    @MockBean
    private InvoiceService invoiceService;

    @MockBean
    private ScoreService scoreService;

    @MockBean
    private SysUserRepository sysUserRepository;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    // =========================================================================
    // 1. Developer Endpoints (/api/developer/**): Only DEVELOPER allowed
    // =========================================================================

    @Test
    @DisplayName("1.1 Anonymous access to /api/developer/audit-logs is denied (401 or 403)")
    void anonymous_developerAuditLogs_denied() throws Exception {
        mockMvc.perform(get("/api/developer/audit-logs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "teacher1", roles = {"TEACHER"})
    @DisplayName("1.2 TEACHER role accessing /api/developer/audit-logs is FORBIDDEN (403)")
    void teacher_developerAuditLogs_forbidden() throws Exception {
        mockMvc.perform(get("/api/developer/audit-logs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "cashier1", roles = {"CASHIER"})
    @DisplayName("1.3 CASHIER role accessing /api/developer/audit-logs is FORBIDDEN (403)")
    void cashier_developerAuditLogs_forbidden() throws Exception {
        mockMvc.perform(get("/api/developer/audit-logs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin1", roles = {"ACADEMIC_ADMIN"})
    @DisplayName("1.4 ACADEMIC_ADMIN role accessing /api/developer/health is FORBIDDEN (403)")
    void academicAdmin_developerHealth_forbidden() throws Exception {
        mockMvc.perform(get("/api/developer/health"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "dev1", roles = {"DEVELOPER"})
    @DisplayName("1.5 DEVELOPER role accessing /api/developer/health is ALLOWED (200)")
    void developer_developerHealth_allowed() throws Exception {
        SystemHealthDto health = new SystemHealthDto();
        health.setDbStatus("UP");
        when(developerService.getSystemHealth()).thenReturn(health);

        mockMvc.perform(get("/api/developer/health"))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // 2. Finance Invoice Endpoints (/api/finance/invoices): TEACHER forbidden
    // =========================================================================

    @Test
    @WithMockUser(username = "teacher1", roles = {"TEACHER"})
    @DisplayName("2.1 TEACHER role accessing /api/finance/invoices is FORBIDDEN (403)")
    void teacher_invoices_forbidden() throws Exception {
        mockMvc.perform(get("/api/finance/invoices"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "cashier1", roles = {"CASHIER"})
    @DisplayName("2.2 CASHIER role accessing /api/finance/invoices is ALLOWED (200)")
    void cashier_invoices_allowed() throws Exception {
        when(invoiceService.getInvoices(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/finance/invoices"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "director1", roles = {"SCHOOL_DIRECTOR"})
    @DisplayName("2.3 SCHOOL_DIRECTOR role accessing /api/finance/invoices is ALLOWED (200)")
    void director_invoices_allowed() throws Exception {
        when(invoiceService.getInvoices(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/finance/invoices"))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // 3. Score Locking Endpoints (/api/scores/lock): Only DIRECTOR/ACADEMIC_ADMIN
    // =========================================================================

    @Test
    @WithMockUser(username = "cashier1", roles = {"CASHIER"})
    @DisplayName("3.1 CASHIER role accessing /api/scores/lock is FORBIDDEN (403)")
    void cashier_scoreLock_forbidden() throws Exception {
        mockMvc.perform(post("/api/scores/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"examId\": 1, \"classId\": 10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "teacher1", roles = {"TEACHER"})
    @DisplayName("3.2 TEACHER role accessing /api/scores/lock is FORBIDDEN (403)")
    void teacher_scoreLock_forbidden() throws Exception {
        mockMvc.perform(post("/api/scores/lock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"examId\": 1, \"classId\": 10}"))
                .andExpect(status().isForbidden());
    }
}
