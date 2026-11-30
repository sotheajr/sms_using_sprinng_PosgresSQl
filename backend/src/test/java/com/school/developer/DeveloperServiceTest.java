package com.school.developer;

import com.school.common.audit.AuditLog;
import com.school.common.audit.AuditLogRepository;
import com.school.common.dto.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private SystemSettingRepository systemSettingRepository;

    @Mock
    private SystemErrorLogRepository systemErrorLogRepository;

    @Mock
    private DataSource dataSource;

    @InjectMocks
    private DeveloperService developerService;

    @Test
    void testSearchAuditLogs_FiltersByUsername() {
        AuditLog log1 = new AuditLog();
        log1.setId(1L);
        log1.setPerformedBy("developer");
        log1.setActionType("LOGIN");
        log1.setEntityName("SYS_USER");
        log1.setCreatedAt(LocalDateTime.now());

        Page<AuditLog> page = new PageImpl<>(List.of(log1));
        when(auditLogRepository.findFilteredAuditLogs(eq("developer"), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(page);

        PageResponse<AuditLogDto> res = developerService.searchAuditLogs("developer", null, null, null, null, 0, 10);
        assertEquals(1, res.getContent().size());
        assertEquals("developer", res.getContent().get(0).getPerformedBy());
        assertEquals("LOGIN", res.getContent().get(0).getActionType());
    }

    @Test
    void testGetSystemHealth_ReturnsDbAndJvmMetrics() throws Exception {
        Connection mockConn = mock(Connection.class);
        Statement mockStmt = mock(Statement.class);
        ResultSet mockRs = mock(ResultSet.class);
        DatabaseMetaData mockMeta = mock(DatabaseMetaData.class);

        when(dataSource.getConnection()).thenReturn(mockConn);
        when(mockConn.createStatement()).thenReturn(mockStmt);
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRs);
        when(mockConn.getMetaData()).thenReturn(mockMeta);
        when(mockMeta.getDatabaseProductName()).thenReturn("Oracle");
        when(mockMeta.getDatabaseProductVersion()).thenReturn("23.0");

        SystemHealthDto health = developerService.getSystemHealth();
        assertEquals("CONNECTED", health.getDbStatus());
        assertTrue(health.getDbVersion().contains("Oracle"));
        assertNotNull(health.getAppVersion());
        assertTrue(health.getJvmMemoryMaxMb() > 0);
    }

    @Test
    void testSupportCard_ReadAndSave() {
        SystemSetting nameSetting = new SystemSetting("SUPPORT_NAME", "ជំនួយការ", "STRING", "Desc", 1L);
        when(systemSettingRepository.findBySettingKeyAndIsDeleted("SUPPORT_NAME", 0)).thenReturn(Optional.of(nameSetting));
        when(systemSettingRepository.findBySettingKeyAndIsDeleted("SUPPORT_PHONE", 0)).thenReturn(Optional.empty());
        when(systemSettingRepository.findBySettingKeyAndIsDeleted("SUPPORT_TELEGRAM", 0)).thenReturn(Optional.empty());

        SupportCardDto card = developerService.getSupportCard();
        assertEquals("ជំនួយការ", card.getSupportName());
        assertEquals("012 345 678", card.getSupportPhone()); // default fallback
    }

    @Test
    void testSystemSettings_UpdatePassMarkAndExchangeRate() {
        UpdateSystemSettingsRequest req = new UpdateSystemSettingsRequest();
        req.setPassMark(new BigDecimal("6.00"));
        req.setReceiptPrefix("INV-");
        req.setDefaultExchangeRate(new BigDecimal("4150"));

        when(systemSettingRepository.findBySettingKeyAndIsDeleted(anyString(), eq(0))).thenReturn(Optional.empty());
        when(systemSettingRepository.save(any(SystemSetting.class))).thenAnswer(inv -> inv.getArgument(0));

        developerService.updateSystemSettings(req, "developer");
        verify(systemSettingRepository, times(3)).save(any(SystemSetting.class));
    }
}
