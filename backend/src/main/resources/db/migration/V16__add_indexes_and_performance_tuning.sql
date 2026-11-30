-- =========================================================================
-- V16: Add comprehensive indexes on Foreign Keys and Search columns
-- for optimal query performance, N+1 avoidance, and fast search.
-- =========================================================================

DECLARE
    PROCEDURE create_index_if_missing(p_idx_name IN VARCHAR2, p_table_name IN VARCHAR2, p_cols IN VARCHAR2) IS
        v_exists NUMBER := 0;
    BEGIN
        SELECT COUNT(*) INTO v_exists FROM user_indexes WHERE UPPER(index_name) = UPPER(p_idx_name);
        IF v_exists = 0 THEN
            EXECUTE IMMEDIATE 'CREATE INDEX ' || p_idx_name || ' ON ' || p_table_name || '(' || p_cols || ')';
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            NULL; -- Ignore if column already uniquely indexed or table not present
    END;
BEGIN
    -- 1. SYS_USER & SECURITY
    create_index_if_missing('IDX_SYS_USER_BRANCH', 'SYS_USER', 'branch_id');
    create_index_if_missing('IDX_SYS_USER_ACTIVE', 'SYS_USER', 'is_active, is_deleted');

    -- 2. USER_ROLE
    create_index_if_missing('IDX_USER_ROLE_USER', 'USER_ROLE', 'user_id');
    create_index_if_missing('IDX_USER_ROLE_ROLE', 'USER_ROLE', 'role_id');

    -- 3. AUDIT_LOG
    create_index_if_missing('IDX_AUDIT_LOG_USER_TIME', 'AUDIT_LOG', 'performed_by, created_at');
    create_index_if_missing('IDX_AUDIT_LOG_ENTITY', 'AUDIT_LOG', 'entity_name, entity_id');
    create_index_if_missing('IDX_AUDIT_LOG_ACTION', 'AUDIT_LOG', 'action_type');

    -- 4. STAFF
    create_index_if_missing('IDX_STAFF_USER', 'STAFF', 'sys_user_id');
    create_index_if_missing('IDX_STAFF_BRANCH', 'STAFF', 'branch_id');
    create_index_if_missing('IDX_STAFF_STATUS', 'STAFF', 'status, is_deleted');

    -- 5. CLASSROOM & CLASSES
    create_index_if_missing('IDX_CLASS_YEAR_GRADE', 'SCHOOL_CLASS', 'academic_year_id, grade_id, is_deleted');
    create_index_if_missing('IDX_CLASS_HOMEROOM', 'SCHOOL_CLASS', 'homeroom_teacher_id, is_deleted');
    create_index_if_missing('IDX_CST_TEACHER', 'CLASS_SUBJECT_TEACHER', 'teacher_id, is_deleted');
    create_index_if_missing('IDX_CST_CLASS_SUBJ', 'CLASS_SUBJECT_TEACHER', 'class_id, subject_id, is_deleted');

    -- 6. TIMETABLE
    create_index_if_missing('IDX_TT_TEACHER_DAY', 'TIMETABLE_ENTRY', 'teacher_id, day_of_week, is_deleted');
    create_index_if_missing('IDX_TT_CLASS_DAY', 'TIMETABLE_ENTRY', 'class_id, day_of_week, is_deleted');
    create_index_if_missing('IDX_TT_ROOM_DAY', 'TIMETABLE_ENTRY', 'room_id, day_of_week, is_deleted');

    -- 7. STUDENTS & ENROLLMENT
    create_index_if_missing('IDX_ENROLL_STUDENT', 'ENROLLMENT', 'student_id, is_deleted');
    create_index_if_missing('IDX_ENROLL_CLASS_YEAR', 'ENROLLMENT', 'school_class_id, academic_year_id, status, is_deleted');
    create_index_if_missing('IDX_ENROLL_BRANCH', 'ENROLLMENT', 'branch_id, is_deleted');

    -- 8. ATTENDANCE
    create_index_if_missing('IDX_ATTEND_ENROLL_DATE', 'ATTENDANCE', 'enrollment_id, attendance_date, is_deleted');
    create_index_if_missing('IDX_ATTEND_DATE_STATUS', 'ATTENDANCE', 'attendance_date, status, is_deleted');

    -- 9. EXAM & SCORES
    create_index_if_missing('IDX_SCORE_EXAM_CLASS', 'SCORE', 'exam_id, enrollment_id, subject_id, is_deleted');
    create_index_if_missing('IDX_RSUMMARY_EXAM_AVG', 'RESULT_SUMMARY', 'exam_id, average_score, is_deleted');
    create_index_if_missing('IDX_RSUMMARY_CLASS_RANK', 'RESULT_SUMMARY', 'class_id, rank_position, is_deleted');

    -- 10. FINANCE & INVOICES
    create_index_if_missing('IDX_INVOICE_ENROLL_STATUS', 'INVOICE', 'enrollment_id, status, is_deleted');
    create_index_if_missing('IDX_INVOICE_YEAR_MONTH', 'INVOICE', 'academic_year_id, billing_month, is_deleted');
    create_index_if_missing('IDX_PAYMENT_PAID_AT', 'PAYMENT', 'paid_at, is_deleted');
    create_index_if_missing('IDX_PAYMENT_INVOICE', 'PAYMENT', 'invoice_id, is_deleted');

    -- 11. POS & INVENTORY
    create_index_if_missing('IDX_POS_SALE_CASHIER_DATE', 'POS_SALE', 'cashier_id, created_at, is_deleted');
    create_index_if_missing('IDX_POS_LINE_SALE_ITEM', 'POS_SALE_LINE', 'pos_sale_id, item_id');
    create_index_if_missing('IDX_STOCK_MOVE_ITEM_DATE', 'STOCK_MOVEMENT', 'item_id, moved_at, is_deleted');
    create_index_if_missing('IDX_EXPENSE_BRANCH_DATE', 'EXPENSE', 'branch_id, expense_date, is_deleted');

    -- 12. LIBRARY & LAB
    create_index_if_missing('IDX_BORROW_BOOK_MEMBER', 'BORROW', 'book_id, member_id, is_deleted');
    create_index_if_missing('IDX_BORROW_DUE_RETURN', 'BORROW', 'due_at, returned_at, is_deleted');
    create_index_if_missing('IDX_LAB_BOOK_DATE_SLOT', 'LAB_BOOKING', 'booking_date, time_slot_id, room_id, is_deleted');
    create_index_if_missing('IDX_LAB_BOOK_TEACHER', 'LAB_BOOKING', 'teacher_id, booking_date, is_deleted');

    -- 13. CALENDAR & PROMOTION
    create_index_if_missing('IDX_EVENT_DATES_TYPE', 'SCHOOL_EVENT', 'start_date, end_date, event_type, is_deleted');
    create_index_if_missing('IDX_PROM_ITEM_BATCH_DEC', 'PROMOTION_ITEM', 'batch_id, decision, is_deleted');
    create_index_if_missing('IDX_PROM_ITEM_TARGET', 'PROMOTION_ITEM', 'target_class_id, is_deleted');

    -- 14. SYSTEM LOGS
    create_index_if_missing('IDX_ERROR_LOG_DATE', 'SYSTEM_ERROR_LOG', 'created_at, is_deleted');
END;
/
