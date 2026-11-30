-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V2)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ២ (Step 2 of 16):
-- 1. ព័ត៌មានសាលារៀន (SCHOOL_INFO - Single Row)
-- 2. សាខាសាលារៀន (BRANCH)
-- 3. ឆ្នាំសិក្សា (ACADEMIC_YEAR) & ឆមាសសិក្សា (TERM)
-- 4. កម្រិតសិក្សា (EDU_LEVEL) & ថ្នាក់រៀន (GRADE)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងព័ត៌មានសាលារៀន (SCHOOL_INFO)
-- ----------------------------------------------------------------------------
CREATE TABLE SCHOOL_INFO (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name_km NVARCHAR2(255) NOT NULL,
    name_en VARCHAR2(255),
    logo VARCHAR2(500),
    address NVARCHAR2(500),
    phone VARCHAR2(50),
    email VARCHAR2(100),
    director_name NVARCHAR2(255),
    stamp_image VARCHAR2(500),
    signature_image VARCHAR2(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT chk_school_info_is_del CHECK (is_deleted IN (0, 1))
);

-- ----------------------------------------------------------------------------
-- ២. តារាងសាខាសាលារៀន (BRANCH)
-- ----------------------------------------------------------------------------
CREATE TABLE BRANCH (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name_km NVARCHAR2(255) NOT NULL,
    name_en VARCHAR2(255),
    code VARCHAR2(50) NOT NULL,
    address NVARCHAR2(500),
    phone VARCHAR2(50),
    email VARCHAR2(100),
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    is_main NUMBER(1) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT chk_branch_is_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_branch_is_main CHECK (is_main IN (0, 1)),
    CONSTRAINT chk_branch_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_branch_code UNIQUE (code)
);

-- ----------------------------------------------------------------------------
-- ៣. តារាងឆ្នាំសិក្សា (ACADEMIC_YEAR)
-- ----------------------------------------------------------------------------
CREATE TABLE ACADEMIC_YEAR (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current NUMBER(1) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT chk_acad_year_is_curr CHECK (is_current IN (0, 1)),
    CONSTRAINT chk_acad_year_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT chk_acad_year_dates CHECK (start_date <= end_date)
);

-- ធានាថានៅក្នុង DB មានឆ្នាំសិក្សា current (is_current=1) តែមួយគត់
CREATE UNIQUE INDEX uq_acad_year_curr ON ACADEMIC_YEAR (
    CASE WHEN is_current = 1 AND is_deleted = 0 THEN 1 ELSE NULL END
);

-- ----------------------------------------------------------------------------
-- ៤. តារាងឆមាសសិក្សា (TERM)
-- ----------------------------------------------------------------------------
CREATE TABLE TERM (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    academic_year_id NUMBER NOT NULL,
    name NVARCHAR2(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    term_order NUMBER(2) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT fk_term_acad_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT chk_term_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT chk_term_dates CHECK (start_date <= end_date)
);

CREATE INDEX idx_term_acad_year ON TERM(academic_year_id);

-- ----------------------------------------------------------------------------
-- ៥. តារាងកម្រិតសិក្សា (EDU_LEVEL)
-- ----------------------------------------------------------------------------
CREATE TABLE EDU_LEVEL (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name_km NVARCHAR2(255) NOT NULL,
    name_en VARCHAR2(255),
    sort_order NUMBER(3) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT chk_edu_level_is_del CHECK (is_deleted IN (0, 1))
);

-- ----------------------------------------------------------------------------
-- ៦. តារាងថ្នាក់រៀន (GRADE)
-- ----------------------------------------------------------------------------
CREATE TABLE GRADE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    edu_level_id NUMBER NOT NULL,
    name_km NVARCHAR2(255) NOT NULL,
    sort_order NUMBER(3) DEFAULT 1 NOT NULL,
    next_grade_id NUMBER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1,
    CONSTRAINT fk_grade_edu_level FOREIGN KEY (edu_level_id) REFERENCES EDU_LEVEL(id),
    CONSTRAINT fk_grade_next_grade FOREIGN KEY (next_grade_id) REFERENCES GRADE(id),
    CONSTRAINT chk_grade_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_grade_edu_level ON GRADE(edu_level_id);
CREATE INDEX idx_grade_next_grade ON GRADE(next_grade_id);

-- ============================================================================
-- SEED DATA សម្រាប់ជំហានទី ២ (Step 2)
-- ============================================================================

-- ១. Seed ព័ត៌មានសាលារៀន (SCHOOL_INFO)
INSERT INTO SCHOOL_INFO (
    name_km, name_en, logo, address, phone, email, director_name,
    stamp_image, signature_image, created_by, updated_by, branch_id
) VALUES (
    N'សាលារៀន ជំនាន់ថ្មី',
    'New Generation School',
    NULL,
    N'រាជធានីភ្នំពេញ ព្រះរាជាណាចក្រកម្ពុជា',
    '012 345 678',
    'info@school.edu.kh',
    N'ឯកឧត្តម បណ្ឌិត នាយកសាលា',
    NULL,
    NULL,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ២. Seed សាខាសាលារៀន (BRANCH)
INSERT INTO BRANCH (
    name_km, name_en, code, address, phone, email, is_active, is_main,
    created_by, updated_by, branch_id
) VALUES (
    N'សាខាទី ១ - ទីស្នាក់ការកណ្តាល',
    'Branch 1 - Headquarter',
    'BR-001',
    N'រាជធានីភ្នំពេញ ព្រះរាជាណាចក្រកម្ពុជា',
    '012 345 678',
    'contact@school.edu.kh',
    1,
    1,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ៣. Seed ឆ្នាំសិក្សា (ACADEMIC_YEAR)
INSERT INTO ACADEMIC_YEAR (
    name, start_date, end_date, is_current, created_by, updated_by, branch_id
) VALUES (
    N'ឆ្នាំសិក្សា ២០២៦-២០២៧',
    TO_DATE('2026-10-01', 'YYYY-MM-DD'),
    TO_DATE('2027-07-31', 'YYYY-MM-DD'),
    1,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ៤. Seed ឆមាសសិក្សា (TERM) សម្រាប់ឆ្នាំសិក្សា ២០២៦-២០២៧ (id = 1)
INSERT INTO TERM (
    academic_year_id, name, start_date, end_date, term_order, created_by, updated_by, branch_id
) VALUES (
    1,
    N'ឆមាសទី ១',
    TO_DATE('2026-10-01', 'YYYY-MM-DD'),
    TO_DATE('2027-02-15', 'YYYY-MM-DD'),
    1,
    'SYSTEM',
    'SYSTEM',
    1
);

INSERT INTO TERM (
    academic_year_id, name, start_date, end_date, term_order, created_by, updated_by, branch_id
) VALUES (
    1,
    N'ឆមាសទី ២',
    TO_DATE('2027-03-01', 'YYYY-MM-DD'),
    TO_DATE('2027-07-31', 'YYYY-MM-DD'),
    2,
    'SYSTEM',
    'SYSTEM',
    1
);

-- ៥. Seed កម្រិតសិក្សា (EDU_LEVEL) តាមស្តង់ដារកម្ពុជា
INSERT INTO EDU_LEVEL (name_km, name_en, sort_order, created_by, updated_by, branch_id)
VALUES (N'មត្តេយ្យសិក្សា', 'Kindergarten', 1, 'SYSTEM', 'SYSTEM', 1);

INSERT INTO EDU_LEVEL (name_km, name_en, sort_order, created_by, updated_by, branch_id)
VALUES (N'បឋមសិក្សា', 'Primary School', 2, 'SYSTEM', 'SYSTEM', 1);

INSERT INTO EDU_LEVEL (name_km, name_en, sort_order, created_by, updated_by, branch_id)
VALUES (N'អនុវិទ្យាល័យ', 'Lower Secondary School', 3, 'SYSTEM', 'SYSTEM', 1);

INSERT INTO EDU_LEVEL (name_km, name_en, sort_order, created_by, updated_by, branch_id)
VALUES (N'វិទ្យាល័យ', 'Upper Secondary School', 4, 'SYSTEM', 'SYSTEM', 1);

-- ៦. Seed ថ្នាក់រៀន (GRADE) ទាំងអស់
-- មត្តេយ្យសិក្សា (Level ID 1)
INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (1, N'មត្តេយ្យកម្រិតទាប', 1, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 1

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (1, N'មត្តេយ្យកម្រិតមធ្យម', 2, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 2

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (1, N'មត្តេយ្យកម្រិតខ្ពស់', 3, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 3

-- បឋមសិក្សា (Level ID 2)
INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ១', 1, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 4

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ២', 2, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 5

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ៣', 3, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 6

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ៤', 4, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 7

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ៥', 5, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 8

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (2, N'ថ្នាក់ទី ៦', 6, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 9

-- អនុវិទ្យាល័យ (Level ID 3)
INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (3, N'ថ្នាក់ទី ៧', 1, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 10

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (3, N'ថ្នាក់ទី ៨', 2, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 11

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (3, N'ថ្នាក់ទី ៩', 3, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 12

-- វិទ្យាល័យ (Level ID 4)
INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (4, N'ថ្នាក់ទី ១០', 1, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 13

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (4, N'ថ្នាក់ទី ១១', 2, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 14

INSERT INTO GRADE (edu_level_id, name_km, sort_order, next_grade_id, created_by, updated_by, branch_id)
VALUES (4, N'ថ្នាក់ទី ១២', 3, NULL, 'SYSTEM', 'SYSTEM', 1); -- ID 15

-- ភ្ជាប់ next_grade_id សម្រាប់លំហូរនៃការឡើងថ្នាក់ (Promotion sequence)
UPDATE GRADE SET next_grade_id = 2 WHERE id = 1;  -- មត្តេយ្យទាប -> មត្តេយ្យមធ្យម
UPDATE GRADE SET next_grade_id = 3 WHERE id = 2;  -- មត្តេយ្យមធ្យម -> មត្តេយ្យខ្ពស់
UPDATE GRADE SET next_grade_id = 4 WHERE id = 3;  -- មត្តេយ្យខ្ពស់ -> ថ្នាក់ទី ១
UPDATE GRADE SET next_grade_id = 5 WHERE id = 4;  -- ថ្នាក់ទី ១ -> ថ្នាក់ទី ២
UPDATE GRADE SET next_grade_id = 6 WHERE id = 5;  -- ថ្នាក់ទី ២ -> ថ្នាក់ទី ៣
UPDATE GRADE SET next_grade_id = 7 WHERE id = 6;  -- ថ្នាក់ទី ៣ -> ថ្នាក់ទី ៤
UPDATE GRADE SET next_grade_id = 8 WHERE id = 7;  -- ថ្នាក់ទី ៤ -> ថ្នាក់ទី ៥
UPDATE GRADE SET next_grade_id = 9 WHERE id = 8;  -- ថ្នាក់ទី ៥ -> ថ្នាក់ទី ៦
UPDATE GRADE SET next_grade_id = 10 WHERE id = 9; -- ថ្នាក់ទី ៦ -> ថ្នាក់ទី ៧
UPDATE GRADE SET next_grade_id = 11 WHERE id = 10; -- ថ្នាក់ទី ៧ -> ថ្នាក់ទី ៨
UPDATE GRADE SET next_grade_id = 12 WHERE id = 11; -- ថ្នាក់ទី ៨ -> ថ្នាក់ទី ៩
UPDATE GRADE SET next_grade_id = 13 WHERE id = 12; -- ថ្នាក់ទី ៩ -> ថ្នាក់ទី ១០
UPDATE GRADE SET next_grade_id = 14 WHERE id = 13; -- ថ្នាក់ទី ១០ -> ថ្នាក់ទី ១១
UPDATE GRADE SET next_grade_id = 15 WHERE id = 14; -- ថ្នាក់ទី ១១ -> ថ្នាក់ទី ១២
-- ថ្នាក់ទី ១២ (id = 15) next_grade_id = NULL

-- កត់ត្រាក្នុង AUDIT_LOG
INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'SCHOOL_INFO', '1', N'បង្កើតព័ត៌មានសាលារៀនដំបូង', 'SYSTEM', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'BRANCH', '1', N'បង្កើតសាខាទីស្នាក់ការកណ្តាលដំបូង', 'SYSTEM', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'ACADEMIC_YEAR', '1', N'បង្កើតឆ្នាំសិក្សាដំបូង ២០២៦-២០២៧', 'SYSTEM', 1);

INSERT INTO AUDIT_LOG (action_type, entity_name, entity_id, action_detail_kh, performed_by, branch_id)
VALUES ('SEED_INIT', 'EDU_LEVEL', '1-4', N'បង្កើតកម្រិតសិក្សា ៤ និងថ្នាក់រៀន ១៥ តាមស្តង់ដារកម្ពុជា', 'SYSTEM', 1);

COMMIT;
