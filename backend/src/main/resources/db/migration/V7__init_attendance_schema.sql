-- ============================================================================
-- V7: Init Attendance Schema & Seed Data (STEP 7 of 16)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System - SMS)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងវត្តមានសិស្ស (ATTENDANCE)
-- ----------------------------------------------------------------------------
CREATE TABLE ATTENDANCE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enrollment_id NUMBER NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR2(20) NOT NULL,
    note NVARCHAR2(500),
    recorded_by VARCHAR2(100) NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_att_enrollment FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id),
    CONSTRAINT chk_att_status CHECK (status IN ('PRESENT', 'ABSENT', 'PERMISSION', 'LATE')),
    CONSTRAINT chk_att_is_deleted CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_att_enroll_date UNIQUE (enrollment_id, attendance_date)
);

-- សន្ទស្សន៍សម្រាប់ស្វែងរកវត្តមានលឿន (Indexes)
CREATE INDEX idx_att_date ON ATTENDANCE(attendance_date, is_deleted);
CREATE INDEX idx_att_enroll ON ATTENDANCE(enrollment_id, is_deleted);
CREATE INDEX idx_att_status ON ATTENDANCE(status, is_deleted);
CREATE INDEX idx_att_branch ON ATTENDANCE(branch_id, is_deleted);

-- ----------------------------------------------------------------------------
-- ២. Seed ទិន្នន័យវត្តមានគំរូសម្រាប់សិស្ស (Sample Attendance Seed)
-- ----------------------------------------------------------------------------
-- កត់ត្រាវត្តមានសម្រាប់សិស្សក្នុងថ្នាក់ទី ៧ក (Enrollment ID 1, 2, 3) សម្រាប់ថ្ងៃម្សិលមិញ និងថ្ងៃនេះ
INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (1, TRUNC(CURRENT_DATE - 1), 'PRESENT', NULL, 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);

INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (2, TRUNC(CURRENT_DATE - 1), 'PERMISSION', N'សុំច្បាប់មើលថែម្ដាយឈឺ', 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);

INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (3, TRUNC(CURRENT_DATE - 1), 'PRESENT', NULL, 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);

-- វត្តមានថ្ងៃនេះ (Today Attendance)
INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (1, TRUNC(CURRENT_DATE), 'PRESENT', NULL, 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);

INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (2, TRUNC(CURRENT_DATE), 'PRESENT', NULL, 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);

INSERT INTO ATTENDANCE (enrollment_id, attendance_date, status, note, recorded_by, created_by, updated_by, branch_id)
VALUES (3, TRUNC(CURRENT_DATE), 'LATE', N'មកយឺត ១០ នាទីដោយសារស្ទះចរាចរណ៍', 'teacher.chenda', 'SYSTEM', 'SYSTEM', 1);
