-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V6)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៦ (Step 6 of 16):
-- 1. សិស្សានុសិស្ស (STUDENT)
-- 2. អាណាព្យាបាល (GUARDIAN)
-- 3. ការចុះឈ្មោះចូលរៀន (ENROLLMENT)
-- 4. គំរូកាតសិស្ស (ID_CARD_TEMPLATE)
-- 5. ការចេញកាតសិស្ស (ID_CARD_ISSUE)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងសិស្សានុសិស្ស (STUDENT)
-- ----------------------------------------------------------------------------
CREATE TABLE STUDENT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL,
    name_km NVARCHAR2(100) NOT NULL,
    name_en VARCHAR2(100),
    gender VARCHAR2(10) NOT NULL,
    dob DATE NOT NULL,
    pob NVARCHAR2(255),
    nationality NVARCHAR2(100) DEFAULT N'ខ្មែរ',
    address NVARCHAR2(500),
    photo VARCHAR2(500),
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT uq_student_code UNIQUE (code),
    CONSTRAINT fk_student_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_student_gender CHECK (gender IN ('MALE', 'FEMALE')),
    CONSTRAINT chk_student_status CHECK (status IN ('ACTIVE', 'TRANSFERRED', 'GRADUATED', 'DROPPED')),
    CONSTRAINT chk_student_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_student_status ON STUDENT(status);
CREATE INDEX idx_student_is_del ON STUDENT(is_deleted);
CREATE INDEX idx_student_branch ON STUDENT(branch_id);

-- ----------------------------------------------------------------------------
-- ២. តារាងអាណាព្យាបាល (GUARDIAN)
-- ----------------------------------------------------------------------------
CREATE TABLE GUARDIAN (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id NUMBER NOT NULL,
    name NVARCHAR2(100) NOT NULL,
    relation NVARCHAR2(50) NOT NULL,
    phone VARCHAR2(50) NOT NULL,
    occupation NVARCHAR2(100),
    is_primary NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_guardian_student FOREIGN KEY (student_id) REFERENCES STUDENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_guardian_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_guardian_is_primary CHECK (is_primary IN (0, 1)),
    CONSTRAINT chk_guardian_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_guardian_student ON GUARDIAN(student_id);
CREATE INDEX idx_guardian_is_del ON GUARDIAN(is_deleted);

-- ----------------------------------------------------------------------------
-- ៣. តារាងការចុះឈ្មោះចូលរៀន (ENROLLMENT)
-- ----------------------------------------------------------------------------
CREATE TABLE ENROLLMENT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id NUMBER NOT NULL,
    class_id NUMBER NOT NULL,
    academic_year_id NUMBER NOT NULL,
    enrolled_date DATE DEFAULT CURRENT_DATE NOT NULL,
    status VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL,
    notes NVARCHAR2(500),
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES STUDENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_enroll_class FOREIGN KEY (class_id) REFERENCES CLASS(id),
    CONSTRAINT fk_enroll_acad_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT fk_enroll_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_enroll_status CHECK (status IN ('ACTIVE', 'TRANSFERRED', 'DROPPED', 'COMPLETED')),
    CONSTRAINT chk_enroll_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_enroll_student ON ENROLLMENT(student_id);
CREATE INDEX idx_enroll_class ON ENROLLMENT(class_id);
CREATE INDEX idx_enroll_year ON ENROLLMENT(academic_year_id);
CREATE INDEX idx_enroll_status ON ENROLLMENT(status);
CREATE INDEX idx_enroll_is_del ON ENROLLMENT(is_deleted);

-- Partial Unique Index: ធានាសិស្សម្នាក់មានការចុះឈ្មោះ ACTIVE តែមួយគត់ក្នុងឆ្នាំសិក្សាដដែល (Rule 2)
CREATE UNIQUE INDEX uq_enroll_student_year ON ENROLLMENT (
    CASE WHEN status = 'ACTIVE' AND is_deleted = 0 THEN student_id ELSE NULL END,
    CASE WHEN status = 'ACTIVE' AND is_deleted = 0 THEN academic_year_id ELSE NULL END
);

-- ----------------------------------------------------------------------------
-- ៤. តារាងគំរូកាតសិស្ស (ID_CARD_TEMPLATE)
-- ----------------------------------------------------------------------------
CREATE TABLE ID_CARD_TEMPLATE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(100) NOT NULL,
    school_name_km NVARCHAR2(255) NOT NULL,
    school_name_en VARCHAR2(255),
    logo_url VARCHAR2(500),
    background_color VARCHAR2(50) DEFAULT '#1e3a8a',
    header_color VARCHAR2(50) DEFAULT '#ffffff',
    footer_text NVARCHAR2(255),
    is_default NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_id_template_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_id_template_is_def CHECK (is_default IN (0, 1)),
    CONSTRAINT chk_id_template_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_id_template_is_del ON ID_CARD_TEMPLATE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៥. តារាងការចេញកាតសិស្ស (ID_CARD_ISSUE)
-- ----------------------------------------------------------------------------
CREATE TABLE ID_CARD_ISSUE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id NUMBER NOT NULL,
    card_no VARCHAR2(50) NOT NULL,
    issued_date DATE DEFAULT CURRENT_DATE NOT NULL,
    expiry_date DATE,
    template_id NUMBER,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT uq_id_card_no UNIQUE (card_no),
    CONSTRAINT fk_id_issue_student FOREIGN KEY (student_id) REFERENCES STUDENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_id_issue_template FOREIGN KEY (template_id) REFERENCES ID_CARD_TEMPLATE(id),
    CONSTRAINT fk_id_issue_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_id_issue_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_id_issue_student ON ID_CARD_ISSUE(student_id);
CREATE INDEX idx_id_issue_is_del ON ID_CARD_ISSUE(is_deleted);

-- ============================================================================
-- SEED DATA សម្រាប់ជំហានទី ៦ (Step 6)
-- ============================================================================

-- ១. Seed គំរូកាតសិស្ស (Default ID Card Template)
INSERT INTO ID_CARD_TEMPLATE (
    name, school_name_km, school_name_en, background_color, header_color, footer_text, is_default, branch_id, created_by, updated_by
) VALUES (
    N'គំរូកាតសិស្សស្តង់ដារ',
    N'សាលារៀន ជំនាន់ថ្មី',
    'NEW GENERATION SCHOOL',
    '#1e3a8a',
    '#ffffff',
    N'កាតនេះត្រូវពាក់ជាប់ខ្លួនពេលចូលរៀន',
    1,
    1,
    'SYSTEM',
    'SYSTEM'
);

-- ២. Seed សិស្សគំរូចំនួន ៣ នាក់ (Sample Students)
INSERT INTO STUDENT (
    code, name_km, name_en, gender, dob, pob, nationality, address, status, branch_id, created_by, updated_by
) VALUES (
    'STU-2026-0001',
    N'កែវ វិចិត្រ',
    'Keo Vicheth',
    'MALE',
    TO_DATE('2013-05-12', 'YYYY-MM-DD'),
    N'រាជធានីភ្នំពេញ',
    N'ខ្មែរ',
    N'ផ្ទះលេខ 12 ផ្លូវ 271 សង្កាត់បឹងទំពុន រាជធានីភ្នំពេញ',
    'ACTIVE',
    1,
    'SYSTEM',
    'SYSTEM'
);

INSERT INTO STUDENT (
    code, name_km, name_en, gender, dob, pob, nationality, address, status, branch_id, created_by, updated_by
) VALUES (
    'STU-2026-0002',
    N'សេង ពិសី',
    'Seng Pisey',
    'FEMALE',
    TO_DATE('2013-08-20', 'YYYY-MM-DD'),
    N'ខេត្តកណ្តាល',
    N'ខ្មែរ',
    N'ភូមិព្រែកតាពៅ សង្កាត់ដើមមៀន ក្រុងតាខ្មៅ',
    'ACTIVE',
    1,
    'SYSTEM',
    'SYSTEM'
);

INSERT INTO STUDENT (
    code, name_km, name_en, gender, dob, pob, nationality, address, status, branch_id, created_by, updated_by
) VALUES (
    'STU-2026-0003',
    N'ចាន់ សុវណ្ណារ៉ា',
    'Chan Sovannara',
    'MALE',
    TO_DATE('2013-11-05', 'YYYY-MM-DD'),
    N'ខេត្តកំពង់ចាម',
    N'ខ្មែរ',
    N'ផ្ទះលេខ 45 ផ្លូវជាតិលេខ 6A ខណ្ឌជ្រោយចង្វារ រាជធានីភ្នំពេញ',
    'ACTIVE',
    1,
    'SYSTEM',
    'SYSTEM'
);

-- ៣. Seed អាណាព្យាបាលសិស្ស (Sample Guardians)
INSERT INTO GUARDIAN (student_id, name, relation, phone, occupation, is_primary, branch_id, created_by, updated_by)
VALUES (1, N'កែវ សុខា', N'ឪពុក', '012888999', N'វិស្វករសំណង់', 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO GUARDIAN (student_id, name, relation, phone, occupation, is_primary, branch_id, created_by, updated_by)
VALUES (2, N'សេង វណ្ណារ៉ា', N'ម្ដាយ', '098777666', N'អាជីវករ', 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO GUARDIAN (student_id, name, relation, phone, occupation, is_primary, branch_id, created_by, updated_by)
VALUES (3, N'ចាន់ ម៉េងហួត', N'ឪពុក', '085333222', N'មន្ត្រីរាជការ', 1, 1, 'SYSTEM', 'SYSTEM');

-- ៤. Seed ការចុះឈ្មោះចូលរៀនក្នុងថ្នាក់ទី ៧ក (Enroll in Class 1 for Year 1)
INSERT INTO ENROLLMENT (student_id, class_id, academic_year_id, enrolled_date, status, branch_id, created_by, updated_by)
VALUES (1, 1, 1, TO_DATE('2026-10-01', 'YYYY-MM-DD'), 'ACTIVE', 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ENROLLMENT (student_id, class_id, academic_year_id, enrolled_date, status, branch_id, created_by, updated_by)
VALUES (2, 1, 1, TO_DATE('2026-10-01', 'YYYY-MM-DD'), 'ACTIVE', 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ENROLLMENT (student_id, class_id, academic_year_id, enrolled_date, status, branch_id, created_by, updated_by)
VALUES (3, 1, 1, TO_DATE('2026-10-01', 'YYYY-MM-DD'), 'ACTIVE', 1, 'SYSTEM', 'SYSTEM');

-- ៥. Seed ការចេញកាតសិស្សគំរូ (Sample ID Card Issues)
INSERT INTO ID_CARD_ISSUE (student_id, card_no, issued_date, expiry_date, template_id, branch_id, created_by, updated_by)
VALUES (1, 'CARD-2026-0001', TO_DATE('2026-10-05', 'YYYY-MM-DD'), TO_DATE('2027-07-31', 'YYYY-MM-DD'), 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ID_CARD_ISSUE (student_id, card_no, issued_date, expiry_date, template_id, branch_id, created_by, updated_by)
VALUES (2, 'CARD-2026-0002', TO_DATE('2026-10-05', 'YYYY-MM-DD'), TO_DATE('2027-07-31', 'YYYY-MM-DD'), 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ID_CARD_ISSUE (student_id, card_no, issued_date, expiry_date, template_id, branch_id, created_by, updated_by)
VALUES (3, 'CARD-2026-0003', TO_DATE('2026-10-05', 'YYYY-MM-DD'), TO_DATE('2027-07-31', 'YYYY-MM-DD'), 1, 1, 'SYSTEM', 'SYSTEM');
