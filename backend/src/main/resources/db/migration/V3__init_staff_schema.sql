-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V3)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៣ (Step 3 of 16):
-- 1. ព័ត៌មានបុគ្គលិក និងគ្រូបង្រៀន (STAFF)
-- 2. កិច្ចសន្យាការងារបុគ្គលិក (STAFF_CONTRACT)
-- 3. កម្រិតវប្បធម៌ និងការអប់រំ (STAFF_EDUCATION)
-- 4. បទពិសោធន៍ការងារ (STAFF_EXPERIENCE)
-- 5. ឯកសារភ្ជាប់ និងលិខិតយោង (STAFF_DOCUMENT)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងព័ត៌មានបុគ្គលិក & គ្រូបង្រៀន (STAFF)
-- ----------------------------------------------------------------------------
CREATE TABLE STAFF (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL,
    name_km NVARCHAR2(100) NOT NULL,
    name_en VARCHAR2(100),
    gender VARCHAR2(10) NOT NULL,
    dob DATE,
    phone VARCHAR2(50) NOT NULL,
    email VARCHAR2(100),
    position VARCHAR2(100) NOT NULL,
    department VARCHAR2(100),
    hire_date DATE NOT NULL,
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL,
    photo VARCHAR2(500),
    sys_user_id NUMBER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT uq_staff_code UNIQUE (code),
    CONSTRAINT uq_staff_phone UNIQUE (phone),
    CONSTRAINT fk_staff_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT fk_staff_sys_user FOREIGN KEY (sys_user_id) REFERENCES SYS_USER(id),
    CONSTRAINT chk_staff_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT chk_staff_gender CHECK (gender IN ('MALE', 'FEMALE')),
    CONSTRAINT chk_staff_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'ON_LEAVE', 'RESIGNED'))
);

CREATE INDEX idx_staff_sys_user ON STAFF(sys_user_id);
CREATE INDEX idx_staff_branch ON STAFF(branch_id);
CREATE INDEX idx_staff_status ON STAFF(status);

-- ----------------------------------------------------------------------------
-- ២. តារាងកិច្ចសន្យាការងារបុគ្គលិក (STAFF_CONTRACT)
-- ----------------------------------------------------------------------------
CREATE TABLE STAFF_CONTRACT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    contract_type VARCHAR2(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    salary NUMBER(18,2) NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL,
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_contract_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT chk_contract_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT chk_contract_curr CHECK (currency IN ('USD', 'KHR')),
    CONSTRAINT chk_contract_status CHECK (status IN ('ACTIVE', 'EXPIRED', 'TERMINATED'))
);

CREATE INDEX idx_contract_staff ON STAFF_CONTRACT(staff_id);

-- ----------------------------------------------------------------------------
-- ៣. តារាងកម្រិតវប្បធម៌ និងការអប់រំ (STAFF_EDUCATION)
-- ----------------------------------------------------------------------------
CREATE TABLE STAFF_EDUCATION (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    degree NVARCHAR2(100) NOT NULL,
    institution NVARCHAR2(255) NOT NULL,
    major NVARCHAR2(100),
    graduated_year NUMBER(4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_edu_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT chk_edu_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_edu_staff ON STAFF_EDUCATION(staff_id);

-- ----------------------------------------------------------------------------
-- ៤. តារាងបទពិសោធន៍ការងារ (STAFF_EXPERIENCE)
-- ----------------------------------------------------------------------------
CREATE TABLE STAFF_EXPERIENCE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    institution_name NVARCHAR2(255) NOT NULL,
    position NVARCHAR2(100) NOT NULL,
    start_date DATE,
    end_date DATE,
    description NVARCHAR2(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_exp_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT chk_exp_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_exp_staff ON STAFF_EXPERIENCE(staff_id);

-- ----------------------------------------------------------------------------
-- ៥. តារាងឯកសារភ្ជាប់ (STAFF_DOCUMENT)
-- ----------------------------------------------------------------------------
CREATE TABLE STAFF_DOCUMENT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    document_name NVARCHAR2(255) NOT NULL,
    file_url VARCHAR2(500) NOT NULL,
    file_type VARCHAR2(100),
    file_size NUMBER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_doc_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT chk_doc_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_doc_staff ON STAFF_DOCUMENT(staff_id);

-- ============================================================================
-- SEED DATA សម្រាប់ជំហានទី ៣ (Step 3)
-- ============================================================================

-- ១. Seed បុគ្គលិកគ្រូបង្រៀនគំរូទី ១
INSERT INTO STAFF (
    code, name_km, name_en, gender, dob, phone, email,
    position, department, hire_date, status, photo, sys_user_id,
    created_by, updated_by, branch_id
) VALUES (
    'STF-2026-0001',
    N'សុខ ចិន្តា',
    'Sok Chenda',
    'MALE',
    TO_DATE('1990-05-12', 'YYYY-MM-DD'),
    '012999888',
    'chenda.sok@school.edu.kh',
    'TEACHER',
    N'បឋមសិក្សា',
    TO_DATE('2024-01-15', 'YYYY-MM-DD'),
    'ACTIVE',
    NULL,
    NULL,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ២. Seed កិច្ចសន្យាការងារ
INSERT INTO STAFF_CONTRACT (
    staff_id, contract_type, start_date, end_date, salary, currency, status,
    created_by, updated_by, branch_id
) VALUES (
    1,
    'FULL_TIME',
    TO_DATE('2024-01-15', 'YYYY-MM-DD'),
    TO_DATE('2026-12-31', 'YYYY-MM-DD'),
    650.00,
    'USD',
    'ACTIVE',
    'SYSTEM',
    'SYSTEM',
    1
);

-- ៣. Seed កម្រិតវប្បធម៌ និងការអប់រំ
INSERT INTO STAFF_EDUCATION (
    staff_id, degree, institution, major, graduated_year,
    created_by, updated_by, branch_id
) VALUES (
    1,
    N'បរិញ្ញាបត្រអប់រំ',
    N'សាកលវិទ្យាល័យភូមិន្ទភ្នំពេញ',
    N'គរុកោសល្យ និងវិធីសាស្ត្របង្រៀន',
    2012,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ៤. Seed បទពិសោធន៍ការងារ
INSERT INTO STAFF_EXPERIENCE (
    staff_id, institution_name, position, start_date, end_date, description,
    created_by, updated_by, branch_id
) VALUES (
    1,
    N'សាលាបឋមសិក្សា វត្តភ្នំ',
    N'គ្រូបង្រៀនថ្នាក់ទី ៤',
    TO_DATE('2013-09-01', 'YYYY-MM-DD'),
    TO_DATE('2023-12-31', 'YYYY-MM-DD'),
    N'បង្រៀនមុខវិជ្ជាគណិតវិទ្យា និងភាសាខ្មែរ សម្រាប់សិស្សបឋមសិក្សា',
    'SYSTEM',
    'SYSTEM',
    1
);

-- កត់ត្រាក្នុង AUDIT_LOG
INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'STAFF', '1', N'បង្កើតទិន្នន័យគ្រូបង្រៀនគំរូដំបូង (សុខ ចិន្តា)', 'SYSTEM', 1);

COMMIT;
