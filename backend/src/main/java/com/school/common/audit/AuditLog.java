package com.school.common.audit;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យកំណត់ត្រាសវនកម្ម (AUDIT_LOG)
 * កត់ត្រាសកម្មភាព បង្កើត កែប្រែ លុប ចូលប្រើប្រាស់ និងអនុម័ត តាមដានសុវត្ថិភាពទូទាំងប្រព័ន្ធ
 */
@Entity
@Table(name = "AUDIT_LOG")
public class AuditLog extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "username", length = 100)
    private String username;

    @Column(name = "action", length = 50)
    private String action; // CREATE, UPDATE, DELETE, LOGIN, LOGOUT, LOGIN_FAILED, APPROVE, PRINT

    @Column(name = "entity_table", length = 100)
    private String entityTable;

    @Column(name = "entity_id", length = 100)
    private String entityId;

    @Nationalized
    @Column(name = "action_detail_kh", length = 1000)
    private String actionDetailKh;

    @Lob
    @Column(name = "old_value")
    private String oldValue;

    @Lob
    @Column(name = "new_value")
    private String newValue;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    // Legacy fields for backward compatibility
    @Column(name = "action_type", length = 50)
    private String actionType;

    @Column(name = "entity_name", length = 100)
    private String entityName;

    @Column(name = "performed_by", length = 100)
    private String performedBy;

    public AuditLog() {}

    @PrePersist
    @Override
    public void prePersist() {
        super.prePersist();
        syncFields();
    }

    @PreUpdate
    @Override
    public void preUpdate() {
        super.preUpdate();
        syncFields();
    }

    private void syncFields() {
        if (action != null && actionType == null) {
            actionType = action;
        } else if (actionType != null && action == null) {
            action = actionType;
        }

        if (entityTable != null && entityName == null) {
            entityName = entityTable;
        } else if (entityName != null && entityTable == null) {
            entityTable = entityName;
        }

        if (username != null && performedBy == null) {
            performedBy = username;
        } else if (performedBy != null && username == null) {
            username = performedBy;
        }

        if (performedBy == null && username == null) {
            performedBy = "SYSTEM";
            username = "SYSTEM";
        }
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username != null ? username : performedBy;
    }

    public void setUsername(String username) {
        this.username = username;
        if (this.performedBy == null) {
            this.performedBy = username;
        }
    }

    public String getAction() {
        return action != null ? action : actionType;
    }

    public void setAction(String action) {
        this.action = action;
        if (this.actionType == null) {
            this.actionType = action;
        }
    }

    public String getEntityTable() {
        return entityTable != null ? entityTable : entityName;
    }

    public void setEntityTable(String entityTable) {
        this.entityTable = entityTable;
        if (this.entityName == null) {
            this.entityName = entityTable;
        }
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

    public String getActionType() {
        return actionType != null ? actionType : action;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
        if (this.action == null) {
            this.action = actionType;
        }
    }

    public String getEntityName() {
        return entityName != null ? entityName : entityTable;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
        if (this.entityTable == null) {
            this.entityTable = entityName;
        }
    }

    public String getPerformedBy() {
        return performedBy != null ? performedBy : username;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
        if (this.username == null) {
            this.username = performedBy;
        }
    }
}
