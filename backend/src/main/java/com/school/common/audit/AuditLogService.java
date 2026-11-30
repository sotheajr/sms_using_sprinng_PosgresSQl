package com.school.common.audit;

import com.school.common.dto.PageResponse;
import com.school.common.exception.ResourceNotFoundException;
import com.school.common.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * សេវាកម្មសម្រាប់កត់ត្រាសវនកម្ម (Audit Log Service)
 */
@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * កត់ត្រាសវនកម្មដោយផ្ទាល់ ជាមួយនឹងប្រតិបត្តិការដាច់ដោយឡែក (REQUIRES_NEW)
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog recordDirect(Long userId, String username, String action, String entityTable,
                                 String entityId, String actionDetailKh, String oldValue, String newValue,
                                 String ipAddress, String userAgent, Long branchId) {
        AuditLog log = new AuditLog();
        log.setUserId(userId != null ? userId : getCurrentUserId());
        String effectiveUsername = (username != null && !username.trim().isEmpty()) ? username : getCurrentUsername();
        log.setUsername(effectiveUsername);
        log.setPerformedBy(effectiveUsername);
        log.setAction(action);
        log.setActionType(action);
        log.setEntityTable(entityTable);
        log.setEntityName(entityTable);
        log.setEntityId(entityId);
        log.setActionDetailKh(actionDetailKh);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setIpAddress(ipAddress != null ? ipAddress : getCurrentClientIp());
        log.setUserAgent(userAgent != null ? (userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent) : getCurrentUserAgent());
        log.setBranchId(branchId != null ? branchId : 1L);
        log.setCreatedBy(effectiveUsername);
        log.setUpdatedBy(effectiveUsername);

        return auditLogRepository.save(log);
    }

    /**
     * Legacy Method: សម្រាប់ភាពឆបគ្នាជាមួយកូដដែលមានស្រាប់
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String actionType, String entityName, String entityId, String actionDetailKh,
                       String oldValue, String newValue, String performedBy, String ipAddress, Long branchId) {
        recordDirect(
                getCurrentUserId(),
                performedBy,
                actionType,
                entityName,
                entityId,
                actionDetailKh,
                oldValue,
                newValue,
                ipAddress,
                getCurrentUserAgent(),
                branchId
        );
    }

    /**
     * ស្វែងរក និងទាញយកកំណត់ត្រាសវនកម្ម តាមលក្ខខណ្ឌចម្រុះ
     */
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponseDto> getAuditLogs(String username, String action, String entityTable,
                                                          LocalDate startDate, LocalDate endDate, String search,
                                                          int page, int size, String sortField, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String field = (sortField != null && !sortField.trim().isEmpty()) ? sortField : "createdAt";
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), Sort.by(direction, field));

        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        String userParam = (username != null && !username.trim().isEmpty() && !"ALL".equalsIgnoreCase(username)) ? username.trim() : null;
        String actionParam = (action != null && !action.trim().isEmpty() && !"ALL".equalsIgnoreCase(action)) ? action.trim().toUpperCase() : null;
        String tableParam = (entityTable != null && !entityTable.trim().isEmpty() && !"ALL".equalsIgnoreCase(entityTable)) ? entityTable.trim() : null;
        String searchParam = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<AuditLog> pageResult = auditLogRepository.findAuditLogsWithFilter(
                userParam, actionParam, tableParam, startDateTime, endDateTime, searchParam, pageable
        );

        List<AuditLogResponseDto> dtos = pageResult.getContent().stream()
                .map(AuditLogResponseDto::fromEntity)
                .toList();

        return PageResponse.of(dtos, pageResult);
    }

    /**
     * ទាញយកព័ត៌មានលម្អិតនៃកំណត់ត្រាសវនកម្មតាម ID
     */
    @Transactional(readOnly = true)
    public AuditLogResponseDto getAuditLogById(Long id) {
        AuditLog log = auditLogRepository.findById(id)
                .filter(l -> l.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("កំណត់ត្រាសវនកម្ម (Audit Log)", String.valueOf(id)));
        return AuditLogResponseDto.fromEntity(log);
    }

    /**
     * ទាញយកបញ្ជីកំណត់ត្រាសវនកម្មសម្រាប់ Excel Export
     */
    @Transactional(readOnly = true)
    public List<AuditLogResponseDto> getAuditLogsForExport(String username, String action, String entityTable,
                                                          LocalDate startDate, LocalDate endDate, String search) {
        Pageable pageable = PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "createdAt"));
        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        String userParam = (username != null && !username.trim().isEmpty() && !"ALL".equalsIgnoreCase(username)) ? username.trim() : null;
        String actionParam = (action != null && !action.trim().isEmpty() && !"ALL".equalsIgnoreCase(action)) ? action.trim().toUpperCase() : null;
        String tableParam = (entityTable != null && !entityTable.trim().isEmpty() && !"ALL".equalsIgnoreCase(entityTable)) ? entityTable.trim() : null;
        String searchParam = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<AuditLog> pageResult = auditLogRepository.findAuditLogsWithFilter(
                userParam, actionParam, tableParam, startDateTime, endDateTime, searchParam, pageable
        );

        return pageResult.getContent().stream()
                .map(AuditLogResponseDto::fromEntity)
                .toList();
    }

    /**
     * រាប់ចំនួនកំណត់ត្រាសវនកម្មសម្រាប់ថ្ងៃនេះ (Today's count)
     */
    @Transactional(readOnly = true)
    public long countTodayAuditLogs() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime endOfToday = LocalDate.now().atTime(LocalTime.MAX);
        return auditLogRepository.countTodayAuditLogs(startOfToday, endOfToday);
    }

    // Helper context utilities
    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return auth.getName();
        }
        return "SYSTEM";
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            if (auth.getPrincipal() instanceof UserPrincipal principal) {
                return principal.getId();
            }
        }
        return null;
    }

    private String getCurrentClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String xf = request.getHeader("X-Forwarded-For");
            if (xf != null && !xf.isEmpty()) {
                return xf.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "UNKNOWN";
    }

    private String getCurrentUserAgent() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ua = request.getHeader("User-Agent");
            if (ua != null && ua.length() > 500) {
                return ua.substring(0, 500);
            }
            return ua;
        }
        return null;
    }
}
