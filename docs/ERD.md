# គំនូសបំព្រួញទំនាក់ទំនងទិន្នន័យ (Entity-Relationship Diagram - ERD)
## ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System - SMS)

ឯកសារនេះបង្ហាញពីស្ថាបត្យកម្មទិន្នន័យពេញលេញនៃប្រព័ន្ធគ្រប់គ្រងសាលារៀន ឆ្លងកាត់ទាំង ១៦ ជំហាន (Step 1 ដល់ Step 16) លើប្រព័ន្ធមូលដ្ឋានទិន្នន័យ **Oracle Database 23ai Free**។

---

```mermaid
erDiagram
    %% ==========================================
    %% 1. Core Security & System Configuration (Step 1 & Step 15)
    %% ==========================================
    SYS_USER ||--o{ USER_ROLE : "has"
    ROLE ||--o{ USER_ROLE : "assigned_to"
    SYS_USER ||--o{ AUDIT_LOG : "performs"
    SYS_USER ||--o{ SYSTEM_ERROR_LOG : "triggers"

    SYS_USER {
        number id PK
        string username UK
        string password_hash
        string full_name_kh
        string full_name_en
        string email
        string phone
        string status
        number branch_id FK
    }

    ROLE {
        number id PK
        string code UK
        string name_km
        string name_en
    }

    USER_ROLE {
        number user_id PK,FK
        number role_id PK,FK
    }

    AUDIT_LOG {
        number id PK
        string action_type
        string entity_name
        string entity_id
        string description
        string username
        timestamp created_at
    }

    SYSTEM_SETTING {
        number id PK
        string setting_key UK
        string setting_value
        string description
    }

    %% ==========================================
    %% 2. Academic Structure & Organization (Step 2, 3, 4)
    %% ==========================================
    BRANCH ||--o{ SCHOOL_CLASS : "operates"
    ACADEMIC_YEAR ||--o{ TERM : "divides_into"
    ACADEMIC_YEAR ||--o{ SCHOOL_CLASS : "schedules"
    EDU_LEVEL ||--o{ GRADE : "groups"
    GRADE ||--o{ SCHOOL_CLASS : "standardizes"
    GRADE ||--o{ SUBJECT_GRADE : "curriculum"
    SUBJECT ||--o{ SUBJECT_GRADE : "belongs_to"

    STAFF ||--o{ CLASS_SUBJECT_TEACHER : "teaches"
    SUBJECT ||--o{ CLASS_SUBJECT_TEACHER : "taught_in"
    SCHOOL_CLASS ||--o{ CLASS_SUBJECT_TEACHER : "includes"
    ROOM ||--o{ SCHOOL_CLASS : "hosts"

    ACADEMIC_YEAR {
        number id PK
        string name UK
        date start_date
        date end_date
        number is_current
    }

    GRADE {
        number id PK
        string code UK
        string name_km
        number next_grade_id FK
    }

    SCHOOL_CLASS {
        number id PK
        string name
        number grade_id FK
        number academic_year_id FK
        number room_id FK
        number homeroom_teacher_id FK
        number capacity
    }

    %% ==========================================
    %% 3. Timetable & Schedule (Step 5 & 14)
    %% ==========================================
    TIME_SLOT ||--o{ TIMETABLE_ENTRY : "slot"
    SCHOOL_CLASS ||--o{ TIMETABLE_ENTRY : "class"
    STAFF ||--o{ TIMETABLE_ENTRY : "teacher"
    ROOM ||--o{ TIMETABLE_ENTRY : "room"
    SUBJECT ||--o{ TIMETABLE_ENTRY : "subject"

    TIMETABLE_ENTRY {
        number id PK
        number class_id FK
        number time_slot_id FK
        number subject_id FK
        number teacher_id FK
        number room_id FK
        string day_of_week
    }

    %% ==========================================
    %% 4. Students & Enrollment (Step 6 & 7)
    %% ==========================================
    STUDENT ||--o{ STUDENT_GUARDIAN : "cared_by"
    GUARDIAN ||--o{ STUDENT_GUARDIAN : "cares_for"
    STUDENT ||--o{ ENROLLMENT : "enrolled"
    SCHOOL_CLASS ||--o{ ENROLLMENT : "contains"
    ENROLLMENT ||--o{ ATTENDANCE : "tracked"

    STUDENT {
        number id PK
        string code UK
        string name_km
        string name_en
        string gender
        date dob
        string photo
    }

    ENROLLMENT {
        number id PK
        number student_id FK
        number class_id FK
        date enrollment_date
        string status
    }

    ATTENDANCE {
        number id PK
        number enrollment_id FK
        date attendance_date
        string status
        string note
    }

    %% ==========================================
    %% 5. Examinations & Grading (Step 8 & 9)
    %% ==========================================
    EXAM ||--o{ SCORE : "evaluated_in"
    ENROLLMENT ||--o{ SCORE : "scored"
    SUBJECT ||--o{ SCORE : "subject"
    EXAM ||--o{ RESULT_SUMMARY : "summarized"
    ENROLLMENT ||--o{ RESULT_SUMMARY : "achieved"
    EXAM ||--o{ HONOR_ROLL : "honored"

    EXAM {
        number id PK
        string name
        string exam_type
        number term_id FK
        string exam_month
    }

    SCORE {
        number id PK
        number exam_id FK
        number enrollment_id FK
        number subject_id FK
        number score_value
    }

    RESULT_SUMMARY {
        number id PK
        number exam_id FK
        number enrollment_id FK
        number total_score
        number average_score
        number rank_position
        string grade_letter
    }

    %% ==========================================
    %% 6. Finance & Billing (Step 10)
    %% ==========================================
    ENROLLMENT ||--o{ INVOICE : "billed_to"
    INVOICE ||--o{ INVOICE_LINE : "details"
    FEE_ITEM ||--o{ INVOICE_LINE : "item"
    INVOICE ||--o{ PAYMENT : "settled_by"

    INVOICE {
        number id PK
        string invoice_no UK
        number enrollment_id FK
        date issue_date
        date due_date
        number total_amount
        number paid_amount
        number balance_amount
        string status
    }

    PAYMENT {
        number id PK
        string receipt_no UK
        number invoice_id FK
        number amount
        string currency
        number exchange_rate
        string payment_method
        timestamp paid_at
    }

    %% ==========================================
    %% 7. Transport & Day Care (Step 11)
    %% ==========================================
    BUS_ROUTE ||--o{ BUS_STOP : "stops"
    BUS_ROUTE ||--o{ BUS_ASSIGNMENT : "assigned"
    STUDENT ||--o{ BUS_ASSIGNMENT : "rides"
    STUDENT ||--o{ DAYCARE_ENROLLMENT : "attends"
    STUDENT ||--o{ DAYCARE_LOG : "logged"

    %% ==========================================
    %% 8. POS & School Inventory (Step 12)
    %% ==========================================
    ITEM_CATEGORY ||--o{ ITEM : "categorizes"
    ITEM ||--o{ STOCK_MOVEMENT : "moves"
    ITEM ||--o{ POS_SALE_LINE : "sold_in"
    POS_SALE ||--o{ POS_SALE_LINE : "contains"
    CASH_SHIFT ||--o{ POS_SALE : "shift"

    ITEM {
        number id PK
        string sku UK
        string barcode
        string name_km
        number price
        number stock_qty
    }

    POS_SALE {
        number id PK
        string sale_no UK
        number cashier_id FK
        number total_amount
        number paid_amount
        string payment_method
        string sale_status
    }

    %% ==========================================
    %% 9. Letters, Library & Computer Lab (Step 13)
    %% ==========================================
    BOOK ||--o{ BORROW : "loaned"
    LIBRARY_MEMBER ||--o{ BORROW : "borrows"
    ROOM ||--o{ COMPUTER : "contains"
    ROOM ||--o{ LAB_BOOKING : "books"

    %% ==========================================
    %% 10. Annual Planning & Promotion Wizard (Step 14)
    %% ==========================================
    PROMOTION_BATCH ||--o{ PROMOTION_ITEM : "evaluates"
    ENROLLMENT ||--o{ PROMOTION_ITEM : "evaluated"
    SCHOOL_CLASS ||--o{ PROMOTION_ITEM : "target_class"

    PROMOTION_BATCH {
        number id PK
        number from_year_id FK
        number to_year_id FK
        string status
        number pass_mark
    }

    PROMOTION_ITEM {
        number id PK
        number batch_id FK
        number enrollment_id FK
        string decision
        number target_class_id FK
    }
```
