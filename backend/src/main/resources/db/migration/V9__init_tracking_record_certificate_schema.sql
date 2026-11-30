-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V9)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៩ (Step 9 of 16):
-- 1. សៀវភៅតាមដានការសិក្សា (STUDY_TRACKING)
-- 2. កំណត់ត្រាសិស្ស និងសៀវភៅសិក្ខាគារិក (STUDENT_RECORD_ENTRY)
-- 3. គំរូប័ណ្ណសរសើរ (CERTIFICATE_TEMPLATE)
-- 4. ការចេញប័ណ្ណសរសើរ (CERTIFICATE_ISSUE)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងសៀវភៅតាមដានការសិក្សា (STUDY_TRACKING)
-- ----------------------------------------------------------------------------
CREATE TABLE STUDY_TRACKING (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id NUMBER NOT NULL,
    tracking_month VARCHAR2(7) NOT NULL, -- e.g. '2026-11'
    teacher_remark NVARCHAR2(1000),
    guardian_signed NUMBER(1) DEFAULT 0 NOT NULL,
    signed_date DATE,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_strack_enroll FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id),
    CONSTRAINT fk_strack_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_strack_gsign CHECK (guardian_signed IN (0, 1)),
    CONSTRAINT chk_strack_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_strack_enroll_month UNIQUE (enrollment_id, tracking_month)
);

CREATE INDEX idx_strack_enroll ON STUDY_TRACKING(enrollment_id);
CREATE INDEX idx_strack_month ON STUDY_TRACKING(tracking_month);
CREATE INDEX idx_strack_is_del ON STUDY_TRACKING(is_deleted);

-- ----------------------------------------------------------------------------
-- ២. តារាងកំណត់ត្រាសិស្សសម្រាប់សៀវភៅសិក្ខាគារិក (STUDENT_RECORD_ENTRY)
-- ----------------------------------------------------------------------------
CREATE TABLE STUDENT_RECORD_ENTRY (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id NUMBER NOT NULL,
    entry_type VARCHAR2(50) NOT NULL, -- CONDUCT, ACADEMIC, TRANSFER, AWARD, DISCIPLINE, HEALTH
    entry_date DATE NOT NULL,
    description NVARCHAR2(1000) NOT NULL,
    recorded_by NUMBER,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_srecord_student FOREIGN KEY (student_id) REFERENCES STUDENT(id),
    CONSTRAINT fk_srecord_recby FOREIGN KEY (recorded_by) REFERENCES SYS_USER(id) ON DELETE SET NULL,
    CONSTRAINT fk_srecord_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_srecord_type CHECK (entry_type IN ('CONDUCT', 'ACADEMIC', 'TRANSFER', 'AWARD', 'DISCIPLINE', 'HEALTH')),
    CONSTRAINT chk_srecord_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_srecord_student ON STUDENT_RECORD_ENTRY(student_id);
CREATE INDEX idx_srecord_type ON STUDENT_RECORD_ENTRY(entry_type);
CREATE INDEX idx_srecord_date ON STUDENT_RECORD_ENTRY(entry_date);
CREATE INDEX idx_srecord_is_del ON STUDENT_RECORD_ENTRY(is_deleted);

-- ----------------------------------------------------------------------------
-- ៣. តារាងគំរូប័ណ្ណសរសើរ (CERTIFICATE_TEMPLATE)
-- ----------------------------------------------------------------------------
CREATE TABLE CERTIFICATE_TEMPLATE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(200) NOT NULL,
    title_km NVARCHAR2(200) NOT NULL,
    background_image VARCHAR2(500),
    layout_json CLOB,
    text_km NCLOB,
    include_stamp NUMBER(1) DEFAULT 1 NOT NULL,
    include_signature NUMBER(1) DEFAULT 1 NOT NULL,
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_ctmpl_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_ctmpl_stamp CHECK (include_stamp IN (0, 1)),
    CONSTRAINT chk_ctmpl_sig CHECK (include_signature IN (0, 1)),
    CONSTRAINT chk_ctmpl_act CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_ctmpl_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_ctmpl_is_del ON CERTIFICATE_TEMPLATE(is_deleted);
CREATE INDEX idx_ctmpl_act ON CERTIFICATE_TEMPLATE(is_active);

-- ----------------------------------------------------------------------------
-- ៤. លំដាប់លេខស៊េរី និងតារាងចេញប័ណ្ណសរសើរ (CERTIFICATE_ISSUE)
-- ----------------------------------------------------------------------------
CREATE SEQUENCE seq_cert_serial START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE CERTIFICATE_ISSUE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    template_id NUMBER NOT NULL,
    student_id NUMBER NOT NULL,
    academic_year_id NUMBER,
    exam_id NUMBER,
    reason NVARCHAR2(500) NOT NULL,
    issued_date DATE NOT NULL,
    serial_no VARCHAR2(50) NOT NULL,
    status VARCHAR2(20) DEFAULT 'ISSUED' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_cissue_tmpl FOREIGN KEY (template_id) REFERENCES CERTIFICATE_TEMPLATE(id),
    CONSTRAINT fk_cissue_student FOREIGN KEY (student_id) REFERENCES STUDENT(id),
    CONSTRAINT fk_cissue_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id) ON DELETE SET NULL,
    CONSTRAINT fk_cissue_exam FOREIGN KEY (exam_id) REFERENCES EXAM(id) ON DELETE SET NULL,
    CONSTRAINT fk_cissue_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT uq_cissue_serial_no UNIQUE (serial_no),
    CONSTRAINT chk_cissue_status CHECK (status IN ('ISSUED', 'REVOKED')),
    CONSTRAINT chk_cissue_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_cissue_student ON CERTIFICATE_ISSUE(student_id);
CREATE INDEX idx_cissue_tmpl ON CERTIFICATE_ISSUE(template_id);
CREATE INDEX idx_cissue_exam ON CERTIFICATE_ISSUE(exam_id);
CREATE INDEX idx_cissue_date ON CERTIFICATE_ISSUE(issued_date);
CREATE INDEX idx_cissue_is_del ON CERTIFICATE_ISSUE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៥. ទិន្នន័យដំបូង (Initial Seed Data)
-- ----------------------------------------------------------------------------

-- ក. គំរូប័ណ្ណសរសើរគំរូ (Certificate Templates)
INSERT INTO CERTIFICATE_TEMPLATE (name, title_km, background_image, layout_json, text_km, include_stamp, include_signature, is_active, branch_id)
VALUES (
    'ប័ណ្ណសរសើរសិស្សឆ្នើមប្រចាំខែ',
    'ប័ណ្ណសរសើរ',
    NULL,
    '{"theme":"gold","primaryColor":"#b45309","borderStyle":"double-gold","orientation":"landscape","fontFamily":"Noto Sans Khmer"}',
    'គណៈគ្រប់គ្រងសាលារៀន សូមសម្តែងនូវការកោតសរសើរ និងលើកទឹកចិត្តយ៉ាងកក់ក្តៅចំពោះ សិស្ស {student_name} នៃ {class_name} ដែលបានខិតខំប្រឹងប្រែងសិក្សា និងទទួលបានជ័យលាភី {reason} ក្នុងឆ្នាំសិក្សា {academic_year}។',
    1, 1, 1, 1
);

INSERT INTO CERTIFICATE_TEMPLATE (name, title_km, background_image, layout_json, text_km, include_stamp, include_signature, is_active, branch_id)
VALUES (
    'លិខិតសរសើរសិស្សពូកែឆ្នើម',
    'លិខិតសរសើរ',
    NULL,
    '{"theme":"emerald","primaryColor":"#047857","borderStyle":"ornate-green","orientation":"landscape","fontFamily":"Noto Sans Khmer"}',
    'ផ្តល់ជូនសិស្ស {student_name} ដើម្បីជាការកត់សម្គាល់ និងលើកទឹកចិត្តចំពោះស្នាដៃ និងលទ្ធផលសិក្សាដ៏ឆ្នើម ក្នុងការប្រឡង {exam_name} ទទួលបាន {reason}។',
    1, 1, 1, 1
);

INSERT INTO CERTIFICATE_TEMPLATE (name, title_km, background_image, layout_json, text_km, include_stamp, include_signature, is_active, branch_id)
VALUES (
    'ប័ណ្ណសរសើរសីលធម៌ និងវិន័យគំរូ',
    'ប័ណ្ណសរសើរសីលធម៌គំរូ',
    NULL,
    '{"theme":"blue","primaryColor":"#1d4ed8","borderStyle":"royal-blue","orientation":"landscape","fontFamily":"Noto Sans Khmer"}',
    'ផ្តល់ជូនសិស្ស {student_name} ដែលជាសិស្សានុសិស្សមានវិន័យ គោរពបទបញ្ជាផ្ទៃក្នុងសាលា មានកិរិយាមារយាទល្អប្រសើរ និងជាគំរូដ៏ប្រពៃក្នុងសង្គមសាលារៀន។',
    1, 1, 1, 1
);

-- ខ. កំណត់ត្រាសិស្សសម្រាប់សៀវភៅសិក្ខាគារិក (Student Record Entries)
INSERT INTO STUDENT_RECORD_ENTRY (student_id, entry_type, entry_date, description, recorded_by, branch_id)
VALUES (
    1, -- STU-2026-0001
    'CONDUCT',
    DATE '2026-10-15',
    'មានកិរិយាមារយាទរៀបរយ សុភាពរាបសារ គោរពវិន័យសាលា និងជួយទុក្ខធុរៈមិត្តភក្តិក្នុងថ្នាក់បានយ៉ាងល្អ។',
    1, 1
);

INSERT INTO STUDENT_RECORD_ENTRY (student_id, entry_type, entry_date, description, recorded_by, branch_id)
VALUES (
    4, -- STU-2026-0004
    'AWARD',
    DATE '2026-11-20',
    'ទទួលបានជ័យលាភីចំណាត់ថ្នាក់លេខ ១ ប្រចាំខែវិច្ឆិកា ២០២៦ ដោយទទួលបានពិន្ទុសរុប ២៨៥.០០ និងមធ្យមភាគ ៩៥.០០។',
    1, 1
);

-- គ. សៀវភៅតាមដានការសិក្សាដំបូងសម្រាប់ STU-2026-0001 (Study Tracking)
INSERT INTO STUDY_TRACKING (enrollment_id, tracking_month, teacher_remark, guardian_signed, signed_date, branch_id)
VALUES (
    1, -- Enrollment 1 (STU-2026-0001)
    '2026-11',
    'សិស្សមានការយកចិត្តទុកដាក់រៀនសូត្រល្អ ឧស្សាហ៍ព្យាយាម និងសហការជាមួយមិត្តរួមថ្នាក់យ៉ាងសកម្ម។',
    1,
    DATE '2026-11-21',
    1
);

COMMIT;
