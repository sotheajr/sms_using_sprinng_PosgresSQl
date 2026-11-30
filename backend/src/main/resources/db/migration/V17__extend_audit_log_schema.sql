-- =========================================================================
-- V17: Extend AUDIT_LOG table schema for ADD-ON B
-- Columns: user_id, username, action, entity_table, user_agent
-- =========================================================================

DECLARE
    PROCEDURE add_column_if_missing(p_table_name IN VARCHAR2, p_col_def IN VARCHAR2, p_col_name IN VARCHAR2) IS
        v_exists NUMBER := 0;
    BEGIN
        SELECT COUNT(*) INTO v_exists FROM user_tab_cols 
        WHERE UPPER(table_name) = UPPER(p_table_name) AND UPPER(column_name) = UPPER(p_col_name);
        IF v_exists = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table_name || ' ADD (' || p_col_def || ')';
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            NULL;
    END;

    PROCEDURE create_index_if_missing(p_idx_name IN VARCHAR2, p_table_name IN VARCHAR2, p_cols IN VARCHAR2) IS
        v_exists NUMBER := 0;
    BEGIN
        SELECT COUNT(*) INTO v_exists FROM user_indexes WHERE UPPER(index_name) = UPPER(p_idx_name);
        IF v_exists = 0 THEN
            EXECUTE IMMEDIATE 'CREATE INDEX ' || p_idx_name || ' ON ' || p_table_name || '(' || p_cols || ')';
        END IF;
    EXCEPTION
        WHEN OTHERS THEN
            NULL;
    END;
BEGIN
    -- 1. Add new columns
    add_column_if_missing('AUDIT_LOG', 'user_id NUMBER(19)', 'user_id');
    add_column_if_missing('AUDIT_LOG', 'user_agent VARCHAR2(500)', 'user_agent');
    add_column_if_missing('AUDIT_LOG', 'action VARCHAR2(50)', 'action');
    add_column_if_missing('AUDIT_LOG', 'entity_table VARCHAR2(100)', 'entity_table');
    add_column_if_missing('AUDIT_LOG', 'username VARCHAR2(100)', 'username');

    -- 2. Synchronize existing rows
    BEGIN
        EXECUTE IMMEDIATE 'UPDATE AUDIT_LOG SET action = action_type, entity_table = entity_name, username = performed_by WHERE action IS NULL';
    EXCEPTION
        WHEN OTHERS THEN NULL;
    END;

    -- 3. Relax NOT NULL on legacy columns for complete flexibility
    BEGIN
        EXECUTE IMMEDIATE 'ALTER TABLE AUDIT_LOG MODIFY (action_type NULL, entity_name NULL, performed_by NULL)';
    EXCEPTION
        WHEN OTHERS THEN NULL;
    END;

    -- 4. Create performance indexes
    create_index_if_missing('IDX_AUDIT_LOG_ACTION_NEW', 'AUDIT_LOG', 'action');
    create_index_if_missing('IDX_AUDIT_LOG_ENTITY_NEW', 'AUDIT_LOG', 'entity_table');
    create_index_if_missing('IDX_AUDIT_LOG_USERNAME', 'AUDIT_LOG', 'username');
    create_index_if_missing('IDX_AUDIT_LOG_USER_ID', 'AUDIT_LOG', 'user_id');
    create_index_if_missing('IDX_AUDIT_LOG_CREATED_AT', 'AUDIT_LOG', 'created_at');
END;
/
