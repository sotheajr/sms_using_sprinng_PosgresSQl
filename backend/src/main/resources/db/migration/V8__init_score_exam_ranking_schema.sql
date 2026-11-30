-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V8)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ៨ (Step 8 of 16):
-- 1. ការប្រឡង (EXAM)
-- 2. កម្រិតពិន្ទុ និងនិទ្ទេស (GRADING_SCALE)
-- 3. ពិន្ទុសិស្ស (SCORE)
-- 4. ការចាក់សោពិន្ទុ (SCORE_LOCK)
-- 5. លទ្ធផលរួម និងចំណាត់ថ្នាក់ (RESULT_SUMMARY)
-- 6. តារាងកិត្តិយស (HONOR_ROLL)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- ១. តារាងការប្រឡង (EXAM)
-- ----------------------------------------------------------------------------
CREATE TABLE EXAM (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name NVARCHAR2(150) NOT NULL,
    exam_type VARCHAR2(20) NOT NULL, -- MONTHLY, TERM, FINAL
    academic_year_id NUMBER NOT NULL,
    term_id NUMBER,
    exam_month NUMBER(2),
    start_date DATE,
    end_date DATE,
    description NVARCHAR2(500),
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_exam_acad_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT fk_exam_term FOREIGN KEY (term_id) REFERENCES TERM(id) ON DELETE SET NULL,
    CONSTRAINT fk_exam_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_exam_type CHECK (exam_type IN ('MONTHLY', 'TERM', 'FINAL')),
    CONSTRAINT chk_exam_month CHECK (exam_month IS NULL OR (exam_month >= 1 AND exam_month <= 12)),
    CONSTRAINT chk_exam_is_act CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_exam_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_exam_acad_year ON EXAM(academic_year_id);
CREATE INDEX idx_exam_term ON EXAM(term_id);
CREATE INDEX idx_exam_type ON EXAM(exam_type);
CREATE INDEX idx_exam_is_del ON EXAM(is_deleted);

-- ----------------------------------------------------------------------------
-- ២. តារាងកម្រិតពិន្ទុ និងនិទ្ទេស (GRADING_SCALE)
-- ----------------------------------------------------------------------------
CREATE TABLE GRADING_SCALE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    min_score NUMBER(5,2) NOT NULL,
    max_score NUMBER(5,2) NOT NULL,
    grade_letter VARCHAR2(10) NOT NULL,
    description_km NVARCHAR2(100) NOT NULL,
    gpa_value NUMBER(3,2) DEFAULT 0.00 NOT NULL,
    sort_order NUMBER(3) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_gs_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_gs_scores CHECK (min_score >= 0 AND max_score >= min_score),
    CONSTRAINT chk_gs_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_gs_is_del ON GRADING_SCALE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៣. តារាងពិន្ទុសិស្ស (SCORE)
-- ----------------------------------------------------------------------------
CREATE TABLE SCORE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exam_id NUMBER NOT NULL,
    enrollment_id NUMBER NOT NULL,
    subject_id NUMBER NOT NULL,
    score_value NUMBER(5,2) NOT NULL,
    notes NVARCHAR2(255),
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_score_exam FOREIGN KEY (exam_id) REFERENCES EXAM(id) ON DELETE CASCADE,
    CONSTRAINT fk_score_enrollment FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_score_subject FOREIGN KEY (subject_id) REFERENCES SUBJECT(id) ON DELETE CASCADE,
    CONSTRAINT fk_score_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_score_val_nonneg CHECK (score_value >= 0),
    CONSTRAINT chk_score_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_score_exam_enroll_subj UNIQUE (exam_id, enrollment_id, subject_id)
);

CREATE INDEX idx_score_exam ON SCORE(exam_id);
CREATE INDEX idx_score_enrollment ON SCORE(enrollment_id);
CREATE INDEX idx_score_subject ON SCORE(subject_id);
CREATE INDEX idx_score_is_del ON SCORE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៤. តារាងការចាក់សោពិន្ទុ (SCORE_LOCK)
-- ----------------------------------------------------------------------------
CREATE TABLE SCORE_LOCK (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exam_id NUMBER NOT NULL,
    class_id NUMBER NOT NULL,
    is_locked NUMBER(1) DEFAULT 1 NOT NULL,
    locked_by VARCHAR2(100) NOT NULL,
    locked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    unlocked_by VARCHAR2(100),
    unlocked_at TIMESTAMP,
    unlock_reason NVARCHAR2(500),
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_slock_exam FOREIGN KEY (exam_id) REFERENCES EXAM(id) ON DELETE CASCADE,
    CONSTRAINT fk_slock_class FOREIGN KEY (class_id) REFERENCES CLASS(id) ON DELETE CASCADE,
    CONSTRAINT fk_slock_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_slock_is_locked CHECK (is_locked IN (0, 1)),
    CONSTRAINT chk_slock_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_slock_exam_class UNIQUE (exam_id, class_id)
);

CREATE INDEX idx_slock_exam ON SCORE_LOCK(exam_id);
CREATE INDEX idx_slock_class ON SCORE_LOCK(class_id);
CREATE INDEX idx_slock_is_del ON SCORE_LOCK(is_deleted);

-- ----------------------------------------------------------------------------
-- ៥. តារាងលទ្ធផលរួម និងចំណាត់ថ្នាក់ (RESULT_SUMMARY)
-- ----------------------------------------------------------------------------
CREATE TABLE RESULT_SUMMARY (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exam_id NUMBER NOT NULL,
    enrollment_id NUMBER NOT NULL,
    class_id NUMBER NOT NULL,
    total_score NUMBER(8,2) DEFAULT 0 NOT NULL,
    total_coefficient NUMBER(6,2) DEFAULT 0 NOT NULL,
    average_score NUMBER(5,2) DEFAULT 0 NOT NULL,
    rank_position NUMBER(4) DEFAULT 1 NOT NULL,
    grade_letter VARCHAR2(10),
    passed NUMBER(1) DEFAULT 1 NOT NULL,
    computed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    computed_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_rsummary_exam FOREIGN KEY (exam_id) REFERENCES EXAM(id) ON DELETE CASCADE,
    CONSTRAINT fk_rsummary_enrollment FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_rsummary_class FOREIGN KEY (class_id) REFERENCES CLASS(id) ON DELETE CASCADE,
    CONSTRAINT fk_rsummary_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_rsummary_passed CHECK (passed IN (0, 1)),
    CONSTRAINT chk_rsummary_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_rsummary_exam_enroll UNIQUE (exam_id, enrollment_id)
);

CREATE INDEX idx_rsummary_exam ON RESULT_SUMMARY(exam_id);
CREATE INDEX idx_rsummary_class ON RESULT_SUMMARY(class_id);
CREATE INDEX idx_rsummary_enrollment ON RESULT_SUMMARY(enrollment_id);
CREATE INDEX idx_rsummary_rank ON RESULT_SUMMARY(rank_position);
CREATE INDEX idx_rsummary_is_del ON RESULT_SUMMARY(is_deleted);

-- ----------------------------------------------------------------------------
-- ៦. តារាងតារាងកិត្តិយស (HONOR_ROLL)
-- ----------------------------------------------------------------------------
CREATE TABLE HONOR_ROLL (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exam_id NUMBER NOT NULL,
    class_id NUMBER NOT NULL,
    enrollment_id NUMBER NOT NULL,
    academic_year_id NUMBER NOT NULL,
    rank_position NUMBER(4) NOT NULL,
    total_score NUMBER(8,2) NOT NULL,
    average_score NUMBER(5,2) NOT NULL,
    grade_letter VARCHAR2(10) NOT NULL,
    honor_title_km NVARCHAR2(255) NOT NULL,
    honor_type VARCHAR2(20) DEFAULT 'CLASS_TOP' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_hroll_exam FOREIGN KEY (exam_id) REFERENCES EXAM(id) ON DELETE CASCADE,
    CONSTRAINT fk_hroll_class FOREIGN KEY (class_id) REFERENCES CLASS(id) ON DELETE CASCADE,
    CONSTRAINT fk_hroll_enrollment FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id) ON DELETE CASCADE,
    CONSTRAINT fk_hroll_acad_year FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT fk_hroll_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_hroll_type CHECK (honor_type IN ('CLASS_TOP', 'GRADE_TOP', 'TERM_TOP', 'YEAR_TOP')),
    CONSTRAINT chk_hroll_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_hroll_exam_enroll UNIQUE (exam_id, enrollment_id)
);

CREATE INDEX idx_hroll_exam ON HONOR_ROLL(exam_id);
CREATE INDEX idx_hroll_class ON HONOR_ROLL(class_id);
CREATE INDEX idx_hroll_enrollment ON HONOR_ROLL(enrollment_id);
CREATE INDEX idx_hroll_rank ON HONOR_ROLL(rank_position);
CREATE INDEX idx_hroll_is_del ON HONOR_ROLL(is_deleted);

-- ----------------------------------------------------------------------------
-- ៧. បញ្ចូលទិន្នន័យគំរូ (Seed Data)
-- ----------------------------------------------------------------------------

-- កម្រិតពិន្ទុ និងនិទ្ទេសស្តង់ដារជាតិកម្ពុជា
INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (90.00, 100.00, 'A', 'ល្អប្រសើរ', 4.00, 1);

INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (80.00, 89.99, 'B', 'ល្អណាស់', 3.50, 2);

INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (70.00, 79.99, 'C', 'ល្អ', 3.00, 3);

INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (60.00, 69.99, 'D', 'ល្អបង្គួរ', 2.50, 4);

INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (50.00, 59.99, 'E', 'មធ្យម', 2.00, 5);

INSERT INTO GRADING_SCALE (min_score, max_score, grade_letter, description_km, gpa_value, sort_order)
VALUES (0.00, 49.99, 'F', 'ធ្លាក់', 0.00, 6);

-- ការប្រឡងគំរូ ២ (ប្រឡងប្រចាំខែវិច្ឆិកា និងប្រឡងឆមាសទី១)
INSERT INTO EXAM (name, exam_type, academic_year_id, term_id, exam_month, start_date, end_date, description)
VALUES ('ប្រឡងប្រចាំខែ វិច្ឆិកា ២០២៦', 'MONTHLY', 1, 1, 11, DATE '2026-11-20', DATE '2026-11-25', 'ការប្រឡងវាស់ស្ទង់សមត្ថភាពប្រចាំខែវិច្ឆិកា សម្រាប់សិស្សគ្រប់កម្រិតថ្នាក់');

INSERT INTO EXAM (name, exam_type, academic_year_id, term_id, exam_month, start_date, end_date, description)
VALUES ('ប្រឡងឆមាសទី ១ (២០២៦-២០២៧)', 'TERM', 1, 1, NULL, DATE '2027-02-01', DATE '2027-02-10', 'ការប្រឡងបញ្ចប់ឆមាសទី ១ ប្រចាំឆ្នាំសិក្សា ២០២៦-២០២៧');

-- ពិន្ទុគំរូសម្រាប់ថ្នាក់ទី ៧ក (Class 1) ក្នុងការប្រឡង Exam 1 (វិច្ឆិកា ២០២៦)
-- សិស្ស ១ (ចាន់ វាសនា, enrollment 1): KHM(1):90, MATH(2):95, PHY(3):85, ENG(10):90 -> Weighted Total = 905, Avg = 90.5
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 1, 1, 90.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 1, 2, 95.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 1, 3, 85.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 1, 10, 90.00);

-- សិស្ស ២ (កែវ សោភា, enrollment 2): KHM(1):95, MATH(2):90, PHY(3):85, ENG(10):90 -> Weighted Total = 905, Avg = 90.5 (ស្មើពិន្ទុជាមួយសិស្ស ១ = ចំណាត់ថ្នាក់លេខ ១ ស្មើគ្នា)
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 2, 1, 95.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 2, 2, 90.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 2, 3, 85.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 2, 10, 90.00);

-- សិស្ស ៣ (ស៊ុំ វិបុល, enrollment 3): KHM(1):75, MATH(2):80, PHY(3):70, ENG(10):75 -> Weighted Total = 755, Avg = 75.5 -> Rank 3
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 3, 1, 75.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 3, 2, 80.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 3, 3, 70.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 3, 10, 75.00);

-- សិស្ស ៤ (ម៉ៅ ស្រីម៉ៅ, enrollment 4): KHM(1):60, MATH(2):65, PHY(3):55, ENG(10):60 -> Weighted Total = 605, Avg = 60.5 -> Rank 4
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 4, 1, 60.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 4, 2, 65.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 4, 3, 55.00);
INSERT INTO SCORE (exam_id, enrollment_id, subject_id, score_value) VALUES (1, 4, 10, 60.00);

-- លទ្ធផលគណនារួចជាស្រេច (RESULT_SUMMARY)
INSERT INTO RESULT_SUMMARY (exam_id, enrollment_id, class_id, total_score, total_coefficient, average_score, rank_position, grade_letter, passed)
VALUES (1, 1, 1, 905.00, 10.00, 90.50, 1, 'A', 1);

INSERT INTO RESULT_SUMMARY (exam_id, enrollment_id, class_id, total_score, total_coefficient, average_score, rank_position, grade_letter, passed)
VALUES (1, 2, 1, 905.00, 10.00, 90.50, 1, 'A', 1);

INSERT INTO RESULT_SUMMARY (exam_id, enrollment_id, class_id, total_score, total_coefficient, average_score, rank_position, grade_letter, passed)
VALUES (1, 3, 1, 755.00, 10.00, 75.50, 3, 'C', 1);

INSERT INTO RESULT_SUMMARY (exam_id, enrollment_id, class_id, total_score, total_coefficient, average_score, rank_position, grade_letter, passed)
VALUES (1, 4, 1, 605.00, 10.00, 60.50, 4, 'D', 1);

-- តារាងកិត្តិយស (HONOR_ROLL) សម្រាប់ចំណាត់ថ្នាក់កំពូល
INSERT INTO HONOR_ROLL (exam_id, class_id, enrollment_id, academic_year_id, rank_position, total_score, average_score, grade_letter, honor_title_km, honor_type)
VALUES (1, 1, 1, 1, 1, 905.00, 90.50, 'A', 'សិស្សពូកែ ចំណាត់ថ្នាក់លេខ ១', 'CLASS_TOP');

INSERT INTO HONOR_ROLL (exam_id, class_id, enrollment_id, academic_year_id, rank_position, total_score, average_score, grade_letter, honor_title_km, honor_type)
VALUES (1, 1, 2, 1, 1, 905.00, 90.50, 'A', 'សិស្សពូកែ ចំណាត់ថ្នាក់លេខ ១', 'CLASS_TOP');
