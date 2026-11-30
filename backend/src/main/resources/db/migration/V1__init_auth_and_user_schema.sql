-- ==============================================================================
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System - SMS)
-- Flyway Migration V1: រៀបចំ Schema មូលដ្ឋានសម្រាប់ Auth, User, Role, Audit Log និង Login History
-- ==============================================================================

-- ១. តារាងតួនាទី (ROLE)
CREATE TABLE ROLE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL CONSTRAINT uq_role_code UNIQUE,
    name_kh NVARCHAR2(100) NOT NULL,
    name_en VARCHAR2(100) NOT NULL,
    description NVARCHAR2(255),
    branch_id NUMBER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_role_deleted CHECK (is_deleted IN (0, 1))
);

-- ២. តារាងគណនីអ្នកប្រើប្រាស់ប្រព័ន្ធ (SYS_USER)
CREATE TABLE SYS_USER (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR2(50) NOT NULL CONSTRAINT uq_user_username UNIQUE,
    password_hash VARCHAR2(255) NOT NULL,
    full_name_kh NVARCHAR2(100) NOT NULL,
    full_name_en VARCHAR2(100),
    email VARCHAR2(100),
    phone_number VARCHAR2(20),
    avatar_url VARCHAR2(500),
    branch_id NUMBER DEFAULT 1,
    is_active NUMBER(1) DEFAULT 1 NOT NULL CONSTRAINT chk_user_active CHECK (is_active IN (0, 1)),
    is_locked NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_user_locked CHECK (is_locked IN (0, 1)),
    failed_login_attempts NUMBER(5) DEFAULT 0 NOT NULL,
    locked_at TIMESTAMP,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_user_deleted CHECK (is_deleted IN (0, 1))
);

-- ៣. តារាងភ្ជាប់អ្នកប្រើប្រាស់ និងតួនាទី (USER_ROLE)
CREATE TABLE USER_ROLE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER NOT NULL CONSTRAINT fk_ur_user REFERENCES SYS_USER(id) ON DELETE CASCADE,
    role_id NUMBER NOT NULL CONSTRAINT fk_ur_role REFERENCES ROLE(id) ON DELETE CASCADE,
    branch_id NUMBER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_ur_deleted CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_user_role UNIQUE (user_id, role_id)
);

-- ៤. តារាងប្រវត្តិការចូលប្រព័ន្ធ (USER_LOGIN_HISTORY)
CREATE TABLE USER_LOGIN_HISTORY (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER CONSTRAINT fk_ulh_user REFERENCES SYS_USER(id) ON DELETE SET NULL,
    username VARCHAR2(50) NOT NULL,
    login_status VARCHAR2(20) NOT NULL, -- SUCCESS, FAILED, LOCKED
    ip_address VARCHAR2(50),
    user_agent VARCHAR2(500),
    failure_reason NVARCHAR2(255),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    branch_id NUMBER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_ulh_deleted CHECK (is_deleted IN (0, 1))
);

-- ៥. តារាងកត់ត្រាសវនកម្ម (AUDIT_LOG)
CREATE TABLE AUDIT_LOG (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    action_type VARCHAR2(50) NOT NULL, -- CREATE, UPDATE, DELETE, RESET_PASSWORD, ACTIVATE, DEACTIVATE
    entity_name VARCHAR2(100) NOT NULL,
    entity_id VARCHAR2(100),
    action_detail_kh NVARCHAR2(1000),
    old_value CLOB,
    new_value CLOB,
    ip_address VARCHAR2(50),
    performed_by VARCHAR2(100) NOT NULL,
    branch_id NUMBER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL CONSTRAINT chk_audit_deleted CHECK (is_deleted IN (0, 1))
);

-- បង្កើត Index សម្រាប់បង្កើនល្បឿនស្វែងរក
CREATE INDEX idx_user_status ON SYS_USER(is_active, is_deleted);
CREATE INDEX idx_user_branch ON SYS_USER(branch_id);
CREATE INDEX idx_ulh_username ON USER_LOGIN_HISTORY(username);
CREATE INDEX idx_audit_entity ON AUDIT_LOG(entity_name, entity_id);

-- ==============================================================================
-- បញ្ចូលទិន្នន័យដំបូង (Initial Seed Data)
-- ==============================================================================

-- បញ្ចូលតួនាទីទាំង ១០ តាម Master Context
INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('DEVELOPER', N'អ្នកអភិវឌ្ឍន៍ប្រព័ន្ធ', 'Developer', N'មានសិទ្ធិពេញលេញលើប្រព័ន្ធទាំងមូល', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('SCHOOL_DIRECTOR', N'នាយកសាលា', 'School Director', N'គ្រប់គ្រង និងតាមដានដំណើរការទូទៅរបស់សាលា', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('ACADEMIC_ADMIN', N'រដ្ឋបាលសិក្សា', 'Academic Administrator', N'គ្រប់គ្រងកិច្ចការសិក្សា កាលវិភាគ និងថ្នាក់រៀន', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('TEACHER', N'គ្រូបង្រៀន', 'Teacher', N'គ្រប់គ្រងការបង្រៀន វត្តមាន និងការបញ្ចូលពិន្ទុសិស្ស', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('ACCOUNTANT', N'គណនេយ្យករ', 'Accountant', N'គ្រប់គ្រងរបាយការណ៍ហិរញ្ញវត្ថុ ចំណូល និងចំណាយ', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('CASHIER', N'បេឡាធិការ', 'Cashier', N'ទទួលការបង់ថ្លៃសិក្សា និងចេញវិក្កយបត្រ', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('HR_OFFICER', N'មន្ត្រីធនធានមនុស្ស', 'HR Officer', N'គ្រប់គ្រងព័ត៌មានបុគ្គលិក កិច្ចសន្យា និងវត្តមានបុគ្គលិក', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('LIBRARIAN', N'បណ្ណារក្ស', 'Librarian', N'គ្រប់គ្រងសៀវភៅ និងការខ្ចី-សងសៀវភៅបណ្ណាល័យ', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('STOREKEEPER', N'អ្នកកាន់ឃ្លាំង', 'Storekeeper', N'គ្រប់គ្រងសម្ភារៈ និងស្តុកទំនិញសាលា', 'SYSTEM', 'SYSTEM');

INSERT INTO ROLE (code, name_kh, name_en, description, created_by, updated_by)
VALUES ('IT_LAB_MANAGER', N'អ្នកគ្រប់គ្រងបន្ទប់កុំព្យូទ័រ', 'IT Lab Manager', N'គ្រប់គ្រងឧបករណ៍បច្ចេកវិទ្យា និងបន្ទប់កុំព្យូទ័រ', 'SYSTEM', 'SYSTEM');

-- បញ្ចូលគណនី Developer (Password: Developer@123)
INSERT INTO SYS_USER (username, password_hash, full_name_kh, full_name_en, email, phone_number, branch_id, is_active, is_locked, failed_login_attempts, created_by, updated_by)
VALUES ('developer', '$2a$10$A6NQ6sc5i0PARj1HekjjqOKJeDSOn2VsbpnvgiiFxqI7tZ8BVdAiW', N'អ្នកគ្រប់គ្រងបច្ចេកទេស', 'System Developer', 'developer@school.com', '012345678', 1, 1, 0, 0, 'SYSTEM', 'SYSTEM');

-- បញ្ចូលគណនី School Director (Password: Director@123)
INSERT INTO SYS_USER (username, password_hash, full_name_kh, full_name_en, email, phone_number, branch_id, is_active, is_locked, failed_login_attempts, created_by, updated_by)
VALUES ('director', '$2a$10$kGjLgs2/0L4BcBchF.A1su18uaT6/ib6XR59iSTLjfeBR5gaJ6/A2', N'លោកនាយកសាលា', 'School Director', 'director@school.com', '012987654', 1, 1, 0, 0, 'SYSTEM', 'SYSTEM');

-- ភ្ជាប់តួនាទីឱ្យគណនី Developer
INSERT INTO USER_ROLE (user_id, role_id, created_by, updated_by)
SELECT u.id, r.id, 'SYSTEM', 'SYSTEM'
FROM SYS_USER u, ROLE r
WHERE u.username = 'developer' AND r.code = 'DEVELOPER';

-- ភ្ជាប់តួនាទីឱ្យគណនី School Director
INSERT INTO USER_ROLE (user_id, role_id, created_by, updated_by)
SELECT u.id, r.id, 'SYSTEM', 'SYSTEM'
FROM SYS_USER u, ROLE r
WHERE u.username = 'director' AND r.code = 'SCHOOL_DIRECTOR';

-- កត់ត្រាក្នុង Audit Log លើការបង្កើតគណនីដំបូង
INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'SYS_USER', '1', N'បង្កើតគណនីអ្នកអភិវឌ្ឍន៍ប្រព័ន្ធដំបូង (developer)', 'SYSTEM', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'SYS_USER', '2', N'បង្កើតគណនីនាយកសាលាដំបូង (director)', 'SYSTEM', 1);

COMMIT;
