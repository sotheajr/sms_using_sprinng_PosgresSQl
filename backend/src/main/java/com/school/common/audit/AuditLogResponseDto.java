package com.school.common.audit;

import java.time.LocalDateTime;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានកំណត់ត្រាសវនកម្ម (Audit Log Response)
 */
public class AuditLogResponseDto {

    private Long id;
    private Long userId;
    private String username;
    private String action;
    private String entityTable;
    private String entityId;
    private String actionDetailKh;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private String userAgent;
    private Long branchId;
    private LocalDateTime createdAt;

    public AuditLogResponseDto() {}

    public static AuditLogResponseDto fromEntity(AuditLog log) {
        if (log == null) return null;
        AuditLogResponseDto dto = new AuditLogResponseDto();
        dto.setId(log.getId());
        dto.setUserId(log.getUserId());
        dto.setUsername(log.getUsername());
        dto.setAction(log.getAction());
        dto.setEntityTable(log.getEntityTable());
        dto.setEntityId(log.getEntityId());
        dto.setActionDetailKh(log.getActionDetailKh());
        dto.setOldValue(log.getOldValue());
        dto.setNewValue(log.getNewValue());
        dto.setIpAddress(log.getIpAddress());
        dto.setUserAgent(log.getUserAgent());
        dto.setBranchId(log.getBranchId());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityTable() {
        return entityTable;
    }

    public void setEntityTable(String entityTable) {
        this.entityTable = entityTable;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getActionDetailKh() {
        return actionDetailKh;
    }

    public void setActionDetailKh(String actionDetailKh) {
        this.actionDetailKh = actionDetailKh;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
