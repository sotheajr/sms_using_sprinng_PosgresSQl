-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V4)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៤ (Step 4 of 16):
-- 1. មុខវិជ្ជា (SUBJECT) & កម្រិតថ្នាក់នៃមុខវិជ្ជា (SUBJECT_GRADE)
-- 2. បន្ទប់រៀន (ROOM)
-- 3. ថ្នាក់រៀន (CLASS)
-- 4. ការចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (CLASS_SUBJECT_TEACHER)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងមុខវិជ្ជា (SUBJECT)
-- ----------------------------------------------------------------------------
CREATE TABLE SUBJECT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL,
    name_km NVARCHAR2(255) NOT NULL,
    name_en VARCHAR2(255),
    coefficient NUMBER(4,2) DEFAULT 1.00 NOT NULL,
    max_score NUMBER(5,2) DEFAULT 100.00 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT uq_subject_code UNIQUE (code),
    CONSTRAINT chk_subject_coeff CHECK (coefficient > 0),
    CONSTRAINT chk_subject_max_score CHECK (max_score > 0),
    CONSTRAINT chk_subject_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_subject_is_del ON SUBJECT(is_deleted);

-- ----------------------------------------------------------------------------
-- ២. តារាងកម្រិតថ្នាក់នៃមុខវិជ្ជា (SUBJECT_GRADE)
-- ----------------------------------------------------------------------------
CREATE TABLE SUBJECT_GRADE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    subject_id NUMBER NOT NULL,
    grade_id NUMBER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_subj_grade_subject FOREIGN KEY (subject_id) REFERENCES SUBJECT(id) ON DELETE CASCADE,
    CONSTRAINT fk_subj_grade_grade FOREIGN KEY (grade_id) REFERENCES GRADE(id) ON DELETE CASCADE,
    CONSTRAINT chk_subj_grade_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_subject_grade UNIQUE (subject_id, grade_id)
);

CREATE INDEX idx_subj_grade_grade ON SUBJECT_GRADE(grade_id);

-- ----------------------------------------------------------------------------
-- ៣. តារាងបន្ទប់រៀន (ROOM)
-- ----------------------------------------------------------------------------
CREATE TABLE ROOM (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(100) NOT NULL,
    capacity NUMBER(4) NOT NULL,
    type VARCHAR2(20) DEFAULT 'CLASSROOM' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_room_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_room_capacity CHECK (capacity > 0),
    CONSTRAINT chk_room_type CHECK (type IN ('CLASSROOM', 'LAB', 'LIBRARY', 'OTHER')),
    CONSTRAINT chk_room_is_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_room_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_room_branch_name UNIQUE (branch_id, name)
);

CREATE INDEX idx_room_type ON ROOM(type);

-- ----------------------------------------------------------------------------
-- ៤. តារាងថ្នាក់រៀន (CLASS)
-- ----------------------------------------------------------------------------
CREATE TABLE CLASS (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(100) NOT NULL,
    grade_id NUMBER NOT NULL,
    academic_year_id NUMBER NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    room_id NUMBER,
    homeroom_teacher_id NUMBER,
    capacity NUMBER(4) DEFAULT 40 NOT NULL,
    shift VARCHAR2(20) DEFAULT 'MORNING' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_class_grade FOREIGN KEY (grade_id) REFERENCES GRADE(id),
    CONSTRAINT fk_class_academic_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT fk_class_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT fk_class_room FOREIGN KEY (room_id) REFERENCES ROOM(id),
    CONSTRAINT fk_class_homeroom_teacher FOREIGN KEY (homeroom_teacher_id) REFERENCES STAFF(id),
    CONSTRAINT chk_class_capacity CHECK (capacity > 0),
    CONSTRAINT chk_class_shift CHECK (shift IN ('MORNING', 'AFTERNOON', 'EVENING')),
    CONSTRAINT chk_class_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_class_grade ON CLASS(grade_id);
CREATE INDEX idx_class_acad_year ON CLASS(academic_year_id);
CREATE INDEX idx_class_branch ON CLASS(branch_id);
CREATE INDEX idx_class_room ON CLASS(room_id);
CREATE INDEX idx_class_teacher ON CLASS(homeroom_teacher_id);

-- ធានាថាឈ្មោះថ្នាក់រៀនមិនជាន់គ្នាក្នុង Grade + Year + Branch (Rule 1)
CREATE UNIQUE INDEX uq_class_name_year_grade ON CLASS (
    CASE WHEN is_deleted = 0 THEN branch_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN academic_year_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN grade_id ELSE NULL END,
    CASE WHEN is_deleted = 0 THEN name ELSE NULL END
);

-- ធានាថាបន្ទប់មួយមិនអាចផ្ទុកថ្នាក់លើសពីមួយក្នុងវេន និងឆ្នាំសិក្សាដូចគ្នា (Rule 4)
CREATE UNIQUE INDEX uq_class_room_shift ON CLASS (
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN academic_year_id ELSE NULL END,
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN room_id ELSE NULL END,
    CASE WHEN room_id IS NOT NULL AND is_deleted = 0 THEN shift ELSE NULL END
);

-- ----------------------------------------------------------------------------
-- ៥. តារាងការចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (CLASS_SUBJECT_TEACHER)
-- ----------------------------------------------------------------------------
CREATE TABLE CLASS_SUBJECT_TEACHER (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    class_id NUMBER NOT NULL,
    subject_id NUMBER NOT NULL,
    teacher_id NUMBER,
    hours_per_week NUMBER(4,1) DEFAULT 2.0 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    CONSTRAINT fk_cst_class FOREIGN KEY (class_id) REFERENCES CLASS(id) ON DELETE CASCADE,
    CONSTRAINT fk_cst_subject FOREIGN KEY (subject_id) REFERENCES SUBJECT(id),
    CONSTRAINT fk_cst_teacher FOREIGN KEY (teacher_id) REFERENCES STAFF(id),
    CONSTRAINT chk_cst_hours CHECK (hours_per_week > 0),
    CONSTRAINT chk_cst_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_class_subject UNIQUE (class_id, subject_id)
);

CREATE INDEX idx_cst_subject ON CLASS_SUBJECT_TEACHER(subject_id);
CREATE INDEX idx_cst_teacher ON CLASS_SUBJECT_TEACHER(teacher_id);

-- ============================================================================
-- SEED DATA សម្រាប់ជំហានទី ៤ (Step 4)
-- ============================================================================

-- ១. Seed មុខវិជ្ជាស្តង់ដារជាតិកម្ពុជាចំនួន ១២ (Seed 12 Subjects)
INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('KHM', N'ភាសាខ្មែរ', 'Khmer Language', 3.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('MATH', N'គណិតវិទ្យា', 'Mathematics', 3.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('PHY', N'រូបវិទ្យា', 'Physics', 2.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('CHEM', N'គីមីវិទ្យា', 'Chemistry', 2.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('BIO', N'ជីវវិទ្យា', 'Biology', 2.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('HIST', N'ប្រវត្តិវិទ្យា', 'History', 1.50, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('GEO', N'ភូមិវិទ្យា', 'Geography', 1.50, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('EARTH', N'ផែនដីវិទ្យា', 'Earth Science', 1.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('CIVIC', N'ពលរដ្ឋវិទ្យា', 'Civics & Moral Education', 1.50, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('ENG', N'ភាសាអង់គ្លេស', 'English Language', 2.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('PE', N'អប់រំកាយ និងកីឡា', 'Physical Education & Sports', 1.00, 100.00, 'SYSTEM', 'SYSTEM');

INSERT INTO SUBJECT (code, name_km, name_en, coefficient, max_score, created_by, updated_by)
VALUES ('ICT', N'ព័ត៌មានវិទ្យា', 'Information Technology', 1.00, 100.00, 'SYSTEM', 'SYSTEM');

-- ២. Seed បន្ទប់រៀនគំរូ (Sample Rooms)
INSERT INTO ROOM (name, capacity, type, branch_id, is_active, created_by, updated_by)
VALUES (N'បន្ទប់ ១០១', 45, 'CLASSROOM', 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ROOM (name, capacity, type, branch_id, is_active, created_by, updated_by)
VALUES (N'បន្ទប់ ១០២', 45, 'CLASSROOM', 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ROOM (name, capacity, type, branch_id, is_active, created_by, updated_by)
VALUES (N'បន្ទប់ពិសោធន៍វិទ្យាសាស្ត្រ', 35, 'LAB', 1, 1, 'SYSTEM', 'SYSTEM');

INSERT INTO ROOM (name, capacity, type, branch_id, is_active, created_by, updated_by)
VALUES (N'បណ្ណាល័យកណ្តាល', 60, 'LIBRARY', 1, 1, 'SYSTEM', 'SYSTEM');

-- ៣. ភ្ជាប់មុខវិជ្ជាទៅនឹងកម្រិតថ្នាក់មធ្យមសិក្សា និងបឋមសិក្សា (Assign subjects to sample grades)
-- ភ្ជាប់មុខវិជ្ជា ភាសាខ្មែរ (1) និង គណិតវិទ្យា (2) ទៅគ្រប់ថ្នាក់ទី ៧ ដល់ ទី ១២ (Grade IDs 10..15)
INSERT INTO SUBJECT_GRADE (subject_id, grade_id, created_by)
SELECT s.id, g.id, 'SYSTEM'
FROM SUBJECT s
CROSS JOIN GRADE g
WHERE g.id >= 10;
