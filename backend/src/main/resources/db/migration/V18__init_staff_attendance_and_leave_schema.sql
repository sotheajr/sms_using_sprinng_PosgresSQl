-- =========================================================================
-- V18: Schema for ADD-ON A - Staff Attendance & Leave Management
-- Tables: STAFF_ATTENDANCE, STAFF_LEAVE
-- System Setting: staff_work_start_time
-- =========================================================================

-- 1. STAFF_ATTENDANCE
CREATE TABLE STAFF_ATTENDANCE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR2(20) NOT NULL, -- PRESENT, ABSENT, LATE, LEAVE, MISSION
    check_in VARCHAR2(10),        -- e.g. '07:50'
    check_out VARCHAR2(10),       -- e.g. '17:00'
    note NVARCHAR2(500),
    recorded_by VARCHAR2(100) NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT uq_staff_att_staff_date UNIQUE (staff_id, attendance_date),
    CONSTRAINT fk_staff_att_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT fk_staff_att_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_staff_att_status CHECK (status IN ('PRESENT', 'ABSENT', 'LATE', 'LEAVE', 'MISSION')),
    CONSTRAINT chk_staff_att_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_staff_att_date ON STAFF_ATTENDANCE(attendance_date, is_deleted);
CREATE INDEX idx_staff_att_staff ON STAFF_ATTENDANCE(staff_id, attendance_date, is_deleted);
CREATE INDEX idx_staff_att_branch_date ON STAFF_ATTENDANCE(branch_id, attendance_date, is_deleted);
CREATE INDEX idx_staff_att_status ON STAFF_ATTENDANCE(status, attendance_date);

-- 2. STAFF_LEAVE
CREATE TABLE STAFF_LEAVE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    staff_id NUMBER NOT NULL,
    leave_type VARCHAR2(20) NOT NULL, -- SICK, ANNUAL, PERSONAL, OTHER
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason NVARCHAR2(500),
    status VARCHAR2(20) DEFAULT 'PENDING' NOT NULL, -- PENDING, APPROVED, REJECTED
    approved_by VARCHAR2(100),
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_staff_leave_staff FOREIGN KEY (staff_id) REFERENCES STAFF(id),
    CONSTRAINT fk_staff_leave_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_staff_leave_type CHECK (leave_type IN ('SICK', 'ANNUAL', 'PERSONAL', 'OTHER')),
    CONSTRAINT chk_staff_leave_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    CONSTRAINT chk_staff_leave_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_staff_leave_staff ON STAFF_LEAVE(staff_id, is_deleted);
CREATE INDEX idx_staff_leave_dates ON STAFF_LEAVE(start_date, end_date, status, is_deleted);
CREATE INDEX idx_staff_leave_branch ON STAFF_LEAVE(branch_id, status, is_deleted);

-- 3. Configured start time system setting
MERGE INTO SYSTEM_SETTING target
USING (
    SELECT 'staff_work_start_time' AS setting_key,
           '08:00' AS setting_value,
           'STRING' AS setting_type,
           N'ម៉ោងចាប់ផ្តើមធ្វើការរបស់បុគ្គលិក (Staff Work Start Time)' AS description,
           1 AS branch_id
    FROM dual
) src
ON (target.setting_key = src.setting_key)
WHEN NOT MATCHED THEN
    INSERT (setting_key, setting_value, setting_type, description, branch_id, created_at, created_by, updated_at, updated_by, is_deleted)
    VALUES (src.setting_key, src.setting_value, src.setting_type, src.description, src.branch_id, CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', 0);

COMMIT;
