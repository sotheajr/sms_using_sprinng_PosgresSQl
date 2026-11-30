-- ==============================================================================
-- V15: ផ្ទាំងគ្រប់គ្រង (Dashboard) & ផ្ទាំងអ្នកអភិវឌ្ឍន៍ (Developer Panel)
-- ==============================================================================

-- ១. តារាងការកំណត់ប្រព័ន្ធ (SYSTEM_SETTING)
CREATE TABLE SYSTEM_SETTING (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    setting_key VARCHAR2(100) NOT NULL UNIQUE,
    setting_value NVARCHAR2(1000),
    setting_type VARCHAR2(50) DEFAULT 'STRING' NOT NULL, -- STRING, NUMBER, BOOLEAN, JSON
    description NVARCHAR2(500),
    branch_id NUMBER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_sys_setting_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_sys_setting_key ON SYSTEM_SETTING(setting_key, is_deleted);

-- ២. តារាងកត់ត្រាកំហុសប្រព័ន្ធ (SYSTEM_ERROR_LOG)
CREATE TABLE SYSTEM_ERROR_LOG (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    error_type VARCHAR2(255) NOT NULL,
    error_message NVARCHAR2(1000) NOT NULL,
    stack_trace CLOB,
    request_uri VARCHAR2(500),
    http_method VARCHAR2(10),
    username VARCHAR2(100),
    ip_address VARCHAR2(50),
    branch_id NUMBER DEFAULT 1,
    is_resolved NUMBER(1) DEFAULT 0 NOT NULL,
    resolved_by VARCHAR2(100),
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_sys_err_deleted CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_sys_err_created ON SYSTEM_ERROR_LOG(created_at, is_deleted);

-- ៣. បញ្ចូលទិន្នន័យការកំណត់ដំបូង (Initial System Settings Seed Data)
INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('SUPPORT_NAME', N'ផ្នែកជំនួយបច្ចេកវិទ្យា (IT Support)', 'STRING', N'ឈ្មោះអ្នកទទួលខុសត្រូវជំនួយបច្ចេកទេស', 'SYSTEM', 'SYSTEM');

INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('SUPPORT_PHONE', '012 345 678', 'STRING', N'លេខទូរស័ព្ទទាក់ទងជំនួយបច្ចេកទេស', 'SYSTEM', 'SYSTEM');

INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('SUPPORT_TELEGRAM', '@school_support', 'STRING', N'Telegram សម្រាប់ទំនាក់ទំនងជំនួយ', 'SYSTEM', 'SYSTEM');

INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('PASS_MARK', '5.00', 'NUMBER', N'ពិន្ទុមធ្យមភាគប្រចាំឆ្នាំអប្បបរមាសម្រាប់ឡើងថ្នាក់', 'SYSTEM', 'SYSTEM');

INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('RECEIPT_PREFIX', 'REC-', 'STRING', N'បុព្វបទនៃលេខបង្កាន់ដៃបង់ប្រាក់', 'SYSTEM', 'SYSTEM');

INSERT INTO SYSTEM_SETTING (setting_key, setting_value, setting_type, description, created_by, updated_by)
VALUES ('DEFAULT_EXCHANGE_RATE', '4100', 'NUMBER', N'អត្រាប្តូរប្រាក់លំនាំដើម USD ទៅ KHR', 'SYSTEM', 'SYSTEM');

-- ៤. បញ្ចូល Audit Log គំរូសម្រាប់ Developer Audit Viewer
INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('LOGIN', 'SYS_USER', '1', N'អ្នកប្រើប្រាស់ developer បានចូលប្រើប្រព័ន្ធដោយជោគជ័យ', 'developer', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('CREATE', 'SCHOOL_EVENT', '1', N'បានបង្កើតព្រឹត្តិការណ៍ឈប់សម្រាកបុណ្យជាតិ', 'director', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('APPROVE', 'PROMOTION_BATCH', '1', N'បានអនុម័តបាច់ឡើងថ្នាក់សិស្សសម្រាប់ឆ្នាំសិក្សាថ្មី', 'director', 1);
