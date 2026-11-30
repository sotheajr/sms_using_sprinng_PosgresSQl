-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V5)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៥ (Step 5 of 16):
-- 1. ម៉ោងសិក្សា (TIME_SLOT)
-- 2. កាលវិភាគបង្រៀន & រៀន (TIMETABLE_ENTRY)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងម៉ោងសិក្សា (TIME_SLOT)
-- ----------------------------------------------------------------------------
CREATE TABLE TIME_SLOT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(100) NOT NULL,
    start_time VARCHAR2(8) NOT NULL,
    end_time VARCHAR2(8) NOT NULL,
    shift VARCHAR2(20) DEFAULT 'MORNING' NOT NULL,
    is_break NUMBER(1) DEFAULT 0 NOT NULL,
    sort_order NUMBER(3) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_time_slot_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_time_slot_shift CHECK (shift IN ('MORNING', 'AFTERNOON', 'EVENING')),
    CONSTRAINT chk_time_slot_is_break CHECK (is_break IN (0, 1)),
    CONSTRAINT chk_time_slot_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_time_slot_shift ON TIME_SLOT(shift);
CREATE INDEX idx_time_slot_is_del ON TIME_SLOT(is_deleted);

CREATE UNIQUE INDEX uq_time_slot_name_shift ON TIME_SLOT (
    CASE WHEN is_deleted = 0 THEN branch_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN shift ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN name ELSE NULL END
);

-- ----------------------------------------------------------------------------
-- ២. តារាងកាលវិភាគបង្រៀន & រៀន (TIMETABLE_ENTRY)
-- ----------------------------------------------------------------------------
CREATE TABLE TIMETABLE_ENTRY (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    class_id NUMBER NOT NULL,
    day_of_week VARCHAR2(20) NOT NULL,
    time_slot_id NUMBER NOT NULL,
    subject_id NUMBER NOT NULL,
    teacher_id NUMBER NOT NULL,
    room_id NUMBER,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_tt_class FOREIGN KEY (class_id) REFERENCES CLASS(id) ON DELETE CASCADE,
    CONSTRAINT fk_tt_time_slot FOREIGN KEY (time_slot_id) REFERENCES TIME_SLOT(id),
    CONSTRAINT fk_tt_subject FOREIGN KEY (subject_id) REFERENCES SUBJECT(id),
    CONSTRAINT fk_tt_teacher FOREIGN KEY (teacher_id) REFERENCES STAFF(id),
    CONSTRAINT fk_tt_room FOREIGN KEY (room_id) REFERENCES ROOM(id),
    CONSTRAINT fk_tt_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_tt_day CHECK (day_of_week IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY')),
    CONSTRAINT chk_tt_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_tt_class ON TIMETABLE_ENTRY(class_id);
CREATE INDEX idx_tt_teacher ON TIMETABLE_ENTRY(teacher_id);
CREATE INDEX idx_tt_room ON TIMETABLE_ENTRY(room_id);
CREATE INDEX idx_tt_slot ON TIMETABLE_ENTRY(time_slot_id);
CREATE INDEX idx_tt_is_del ON TIMETABLE_ENTRY(is_deleted);

-- Partial Unique Indexes ធានាភាពមិនជាន់គ្នានៅកម្រិត Database (Conflict Rejection)
-- 1. ធានាថ្នាក់មួយមិនអាចមាន ២ មុខវិជ្ជាក្នុងម៉ោង និងថ្ងៃតែមួយ
CREATE UNIQUE INDEX uq_tt_class_slot ON TIMETABLE_ENTRY (
    CASE WHEN is_deleted = 0 THEN class_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN day_of_week ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN time_slot_id ELSE NULL END
);

-- 2. ធានាគ្រូម្នាក់មិនអាចបង្រៀន ២ ថ្នាក់ក្នុងម៉ោង និងថ្ងៃតែមួយ
CREATE UNIQUE INDEX uq_tt_teacher_slot ON TIMETABLE_ENTRY (
    CASE WHEN is_deleted = 0 THEN teacher_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN day_of_week ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN time_slot_id ELSE NULL END
);

-- 3. ធានាបន្ទប់មួយមិនអាចប្រើប្រាស់ដោយ ២ ថ្នាក់ក្នុងម៉ោង និងថ្ងៃតែមួយ
CREATE UNIQUE INDEX uq_tt_room_slot ON TIMETABLE_ENTRY (
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN room_id ELSE NULL END,
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN day_of_week ELSE NULL END,
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN time_slot_id ELSE NULL END
);

-- ============================================================================
-- SEED DATA សម្រាប់ជំហានទី ៥ (Step 5)
-- ============================================================================

-- ១. Seed ម៉ោងសិក្សាវេនព្រឹក (Morning Shift Time Slots)
INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ១', '07:00', '07:45', 'MORNING', 0, 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ២', '07:50', '08:35', 'MORNING', 0, 2, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងសម្រាកលំហែកាយ', '08:35', '08:50', 'MORNING', 1, 3, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៣', '08:50', '09:35', 'MORNING', 0, 4, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៤', '09:40', '10:25', 'MORNING', 0, 5, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៥', '10:30', '11:15', 'MORNING', 0, 6, 1, 'SYSTEM', 'SYSTEM');

-- ២. Seed ម៉ោងសិក្សាវេនរសៀល (Afternoon Shift Time Slots)
INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ១', '13:00', '13:45', 'AFTERNOON', 0, 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ២', '13:50', '14:35', 'AFTERNOON', 0, 2, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងសម្រាកលំហែកាយ', '14:35', '14:50', 'AFTERNOON', 1, 3, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៣', '14:50', '15:35', 'AFTERNOON', 0, 4, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៤', '15:40', '16:25', 'AFTERNOON', 0, 5, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO TIME_SLOT (name, start_time, end_time, shift, is_break, sort_order, branch_id, created_by, updated_by)
VALUES (N'ម៉ោងទី ៥', '16:30', '17:15', 'AFTERNOON', 0, 6, 1, 'SYSTEM', 'SYSTEM');
