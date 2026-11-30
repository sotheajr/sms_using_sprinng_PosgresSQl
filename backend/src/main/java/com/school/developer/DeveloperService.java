package com.school.developer;

import com.school.common.audit.AuditLog;
import com.school.common.audit.AuditLogRepository;
import com.school.common.dto.PageResponse;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeveloperService {

    private static final Logger log = LoggerFactory.getLogger(DeveloperService.class);

    private final AuditLogRepository auditLogRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final SystemErrorLogRepository systemErrorLogRepository;
    private final DataSource dataSource;

    public DeveloperService(
            AuditLogRepository auditLogRepository,
            SystemSettingRepository systemSettingRepository,
            SystemErrorLogRepository systemErrorLogRepository,
            DataSource dataSource
    ) {
        this.auditLogRepository = auditLogRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.systemErrorLogRepository = systemErrorLogRepository;
        this.dataSource = dataSource;
    }

    /**
     * ស្វែងរកកំណត់ត្រាសវនកម្ម (Audit Logs Search)
     */
    @Transactional(readOnly = true)
    public PageResponse<AuditLogDto> searchAuditLogs(
            String username,
            String actionType,
            String entityName,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));

        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        String userParam = (username != null && !username.trim().isEmpty()) ? username.trim() : null;
        String actionParam = (actionType != null && !actionType.trim().isEmpty() && !"ALL".equalsIgnoreCase(actionType))
                ? actionType.trim().toUpperCase() : null;
        String entityParam = (entityName != null && !entityName.trim().isEmpty() && !"ALL".equalsIgnoreCase(entityName))
                ? entityName.trim() : null;

        Page<AuditLog> pageResult = auditLogRepository.findFilteredAuditLogs(
                userParam, actionParam, entityParam, startDateTime, endDateTime, pageable
        );

        List<AuditLogDto> dtos = pageResult.getContent().stream()
                .map(this::mapAuditLogToDto)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, pageResult);
    }

    /**
     * ពិនិត្យសុខភាពប្រព័ន្ធ (System Health Check)
     */
    public SystemHealthDto getSystemHealth() {
        SystemHealthDto dto = new SystemHealthDto();
        dto.setAppVersion("1.0.0-SNAPSHOT (Step 15)");

        // 1. JVM Uptime
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        dto.setUptimeSeconds(uptimeMs / 1000);
        dto.setUptimeFormatted(formatUptime(uptimeMs));
        dto.setErrorLogCount(systemErrorLogRepository.countByIsDeleted(0));

        // 2. JVM Memory
        Runtime runtime = Runtime.getRuntime();
        long maxMem = runtime.maxMemory() / (1024 * 1024);
        long totalMem = runtime.totalMemory() / (1024 * 1024);
        long freeMem = runtime.freeMemory() / (1024 * 1024);
        long usedMem = totalMem - freeMem;

        dto.setJvmMemoryMaxMb(maxMem);
        dto.setJvmMemoryUsedMb(usedMem);
        dto.setJvmMemoryFreeMb(freeMem);

        // 3. Database Connection & Latency
        long start = System.currentTimeMillis();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1 FROM DUAL")) {

            long latency = System.currentTimeMillis() - start;
            dto.setDbLatencyMs(latency);
            dto.setDbStatus("CONNECTED");

            DatabaseMetaData metaData = conn.getMetaData();
            dto.setDbVersion(metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());

            // Active Connections from HikariCP
            if (dataSource instanceof HikariDataSource hikariDataSource) {
                HikariPoolMXBean poolBean = hikariDataSource.getHikariPoolMXBean();
                if (poolBean != null) {
                    dto.setActiveDbConnections(poolBean.getActiveConnections());
                }
            }
        } catch (Exception e) {
            log.error("Database health check error: {}", e.getMessage());
            dto.setDbStatus("DISCONNECTED: " + e.getMessage());
            dto.setDbLatencyMs(-1L);
            dto.setDbVersion("Oracle 23ai (Error reading)");
        }

        return dto;
    }

    /**
     * ទាញយកកំហុសថ្មីៗ (Recent Errors)
     */
    @Transactional(readOnly = true)
    public List<SystemErrorLogDto> getRecentErrors() {
        return systemErrorLogRepository.findTop20ByIsDeletedOrderByCreatedAtDesc(0)
                .stream()
                .map(this::mapErrorToDto)
                .collect(Collectors.toList());
    }

    /**
     * កត់ត្រាកំហុសចូលតារាង SYSTEM_ERROR_LOG
     */
    @Transactional
    public void recordError(String errorType, String errorMessage, String stackTrace, String uri, String method, String username, String ip) {
        try {
            SystemErrorLog logEntry = new SystemErrorLog();
            logEntry.setErrorType(errorType != null ? errorType : "UNKNOWN_ERROR");
            logEntry.setErrorMessage(errorMessage != null ? errorMessage.substring(0, Math.min(1000, errorMessage.length())) : "No message");
            logEntry.setStackTrace(stackTrace);
            logEntry.setRequestUri(uri);
            logEntry.setHttpMethod(method);
            logEntry.setUsername(username != null ? username : "ANONYMOUS");
            logEntry.setIpAddress(ip);
            logEntry.setCreatedBy(username != null ? username : "SYSTEM");

            systemErrorLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to persist SystemErrorLog: {}", e.getMessage());
        }
    }

    /**
     * ទាញយកព័ត៌មាន Support Card
     */
    @Transactional(readOnly = true)
    public SupportCardDto getSupportCard() {
        String name = getSettingValue("SUPPORT_NAME", "ផ្នែកជំនួយបច្ចេកវិទ្យា (IT Support)");
        String phone = getSettingValue("SUPPORT_PHONE", "012 345 678");
        String telegram = getSettingValue("SUPPORT_TELEGRAM", "@school_support");

        return new SupportCardDto(name, phone, telegram, LocalDateTime.now());
    }

    /**
     * កែសម្រួល Support Card (PreAuthorize: DEVELOPER)
     */
    @Transactional
    public SupportCardDto updateSupportCard(UpdateSupportCardRequest req, String username) {
        saveOrUpdateSetting("SUPPORT_NAME", req.getSupportName(), "STRING", "ឈ្មោះផ្នែកជំនួយ", username);
        saveOrUpdateSetting("SUPPORT_PHONE", req.getSupportPhone(), "STRING", "លេខទូរស័ព្ទជំនួយ", username);
        saveOrUpdateSetting("SUPPORT_TELEGRAM", req.getSupportTelegram(), "STRING", "Telegram ជំនួយ", username);

        return getSupportCard();
    }

    /**
     * ទាញយកការកំណត់ប្រព័ន្ធ (System Settings)
     */
    @Transactional(readOnly = true)
    public SystemSettingsDto getSystemSettings() {
        SystemSettingsDto dto = new SystemSettingsDto();

        String passMarkStr = getSettingValue("PASS_MARK", "5.00");
        try {
            dto.setPassMark(new BigDecimal(passMarkStr));
        } catch (Exception e) {
            dto.setPassMark(new BigDecimal("5.00"));
        }

        dto.setReceiptPrefix(getSettingValue("RECEIPT_PREFIX", "REC-"));

        String rateStr = getSettingValue("DEFAULT_EXCHANGE_RATE", "4100");
        try {
            dto.setDefaultExchangeRate(new BigDecimal(rateStr));
        } catch (Exception e) {
            dto.setDefaultExchangeRate(new BigDecimal("4100"));
        }

        dto.setSupportName(getSettingValue("SUPPORT_NAME", "ផ្នែកជំនួយបច្ចេកវិទ្យា (IT Support)"));
        dto.setSupportPhone(getSettingValue("SUPPORT_PHONE", "012 345 678"));
        dto.setSupportTelegram(getSettingValue("SUPPORT_TELEGRAM", "@school_support"));

        return dto;
    }

    /**
     * កែសម្រួលការកំណត់ប្រព័ន្ធ (PreAuthorize: DEVELOPER)
     */
    @Transactional
    public SystemSettingsDto updateSystemSettings(UpdateSystemSettingsRequest req, String username) {
        if (req.getPassMark() != null) {
            saveOrUpdateSetting("PASS_MARK", req.getPassMark().toString(), "NUMBER", "ពិន្ទុមធ្យមភាគប្រចាំឆ្នាំជាប់", username);
        }
        if (req.getReceiptPrefix() != null) {
            saveOrUpdateSetting("RECEIPT_PREFIX", req.getReceiptPrefix().trim(), "STRING", "បុព្វបទលេខបង្កាន់ដៃ", username);
        }
        if (req.getDefaultExchangeRate() != null) {
            saveOrUpdateSetting("DEFAULT_EXCHANGE_RATE", req.getDefaultExchangeRate().toString(), "NUMBER", "អត្រាប្តូរប្រាក់ USD ទៅ KHR", username);
        }

        return getSystemSettings();
    }

    // Helper methods
    private String getSettingValue(String key, String defaultValue) {
        return systemSettingRepository.findBySettingKeyAndIsDeleted(key, 0)
                .map(SystemSetting::getSettingValue)
                .orElse(defaultValue);
    }

    private void saveOrUpdateSetting(String key, String value, String type, String desc, String username) {
        SystemSetting setting = systemSettingRepository.findBySettingKeyAndIsDeleted(key, 0)
                .orElseGet(() -> {
                    SystemSetting s = new SystemSetting();
                    s.setSettingKey(key);
                    s.setCreatedBy(username != null ? username : "SYSTEM");
                    return s;
                });

        setting.setSettingValue(value != null ? value.trim() : null);
        setting.setSettingType(type != null ? type : "STRING");
        setting.setDescription(desc);
        setting.setUpdatedBy(username != null ? username : "SYSTEM");
        setting.setUpdatedAt(LocalDateTime.now());

        systemSettingRepository.save(setting);
    }

    private String formatUptime(long uptimeMs) {
        long seconds = uptimeMs / 1000;
        long days = seconds / (24 * 3600);
        long hours = (seconds % (24 * 3600)) / 3600;
        long minutes = (seconds % 3600) / 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append(" ថ្ងៃ ");
        if (hours > 0 || days > 0) sb.append(hours).append(" ម៉ោង ");
        sb.append(minutes).append(" នាទី");
        return sb.toString();
    }

    private AuditLogDto mapAuditLogToDto(AuditLog log) {
        AuditLogDto dto = new AuditLogDto();
        dto.setId(log.getId());
        dto.setActionType(log.getActionType());
        dto.setEntityName(log.getEntityName());
        dto.setEntityId(log.getEntityId());
        dto.setActionDetailKh(log.getActionDetailKh());
        dto.setOldValue(log.getOldValue());
        dto.setNewValue(log.getNewValue());
        dto.setIpAddress(log.getIpAddress());
        dto.setPerformedBy(log.getPerformedBy());
        dto.setBranchId(log.getBranchId());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }

    private SystemErrorLogDto mapErrorToDto(SystemErrorLog err) {
        SystemErrorLogDto dto = new SystemErrorLogDto();
        dto.setId(err.getId());
        dto.setErrorType(err.getErrorType());
        dto.setErrorMessage(err.getErrorMessage());
        dto.setStackTrace(err.getStackTrace());
        dto.setRequestUri(err.getRequestUri());
        dto.setHttpMethod(err.getHttpMethod());
        dto.setUsername(err.getUsername());
        dto.setIpAddress(err.getIpAddress());
        dto.setIsResolved(err.getIsResolved());
        dto.setCreatedAt(err.getCreatedAt());
        return dto;
    }
}
