-- ============================================================================
-- ឯកសារបន្លាស់ប្តូរទិន្នន័យ (Flyway Migration V10)
-- ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System)
-- ជំហានទី ១០ (Step 10 of 16):
-- 1. អត្រាប្តូរប្រាក់ (EXCHANGE_RATE)
-- 2. ប្រភេទថ្លៃសិក្សា & សេវាកម្ម (FEE_ITEM)
-- 3. ច្បាប់បញ្ចុះតម្លៃ (DISCOUNT_RULE)
-- 4. វិក្កយបត្រ (INVOICE)
-- 5. បន្ទាត់វិក្កយបត្រ (INVOICE_LINE) - រចនាត្រៀមសម្រាប់ Bus & Daycare (Step 11)
-- 6. ការទូទាត់ប្រាក់ & បង្កាន់ដៃ (PAYMENT)
-- ============================================================================

-- Sequence សម្រាប់លេខវិក្កយបត្រ និងបង្កាន់ដៃទទួលប្រាក់
CREATE SEQUENCE seq_invoice_no START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE seq_receipt_no START WITH 1 INCREMENT BY 1 NOCACHE;

-- ----------------------------------------------------------------------------
-- ១. តារាងអត្រាប្តូរប្រាក់ (EXCHANGE_RATE)
-- ----------------------------------------------------------------------------
CREATE TABLE EXCHANGE_RATE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    rate_date DATE NOT NULL,
    usd_to_khr NUMBER(10, 2) NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_exch_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_exch_is_del CHECK (is_deleted IN (0, 1)),
    CONSTRAINT uq_exch_rate_date UNIQUE (rate_date)
);

CREATE INDEX idx_exch_is_del ON EXCHANGE_RATE(is_deleted);

-- ----------------------------------------------------------------------------
-- ២. តារាងប្រភេទថ្លៃសិក្សា និងសេវាកម្ម (FEE_ITEM)
-- ----------------------------------------------------------------------------
CREATE TABLE FEE_ITEM (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL UNIQUE,
    name_km NVARCHAR2(255) NOT NULL,
    name_en VARCHAR2(255),
    fee_type VARCHAR2(50) NOT NULL, -- TUITION, SERVICE, UNIFORM, BOOK, OTHER
    amount NUMBER(12, 2) NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL, -- USD, KHR
    grade_id NUMBER, -- Nullable: applies to all grades if null
    frequency VARCHAR2(20) DEFAULT 'MONTHLY' NOT NULL, -- MONTHLY, TERM, YEARLY, ONE_TIME
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_fee_grade FOREIGN KEY (grade_id) REFERENCES GRADE(id) ON DELETE SET NULL,
    CONSTRAINT fk_fee_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_fee_type CHECK (fee_type IN ('TUITION', 'SERVICE', 'UNIFORM', 'BOOK', 'OTHER')),
    CONSTRAINT chk_fee_freq CHECK (frequency IN ('MONTHLY', 'TERM', 'YEARLY', 'ONE_TIME')),
    CONSTRAINT chk_fee_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_fee_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_fee_type ON FEE_ITEM(fee_type);
CREATE INDEX idx_fee_grade ON FEE_ITEM(grade_id);
CREATE INDEX idx_fee_is_del ON FEE_ITEM(is_deleted);

-- ----------------------------------------------------------------------------
-- ៣. តារាងច្បាប់បញ្ចុះតម្លៃ (DISCOUNT_RULE)
-- ----------------------------------------------------------------------------
CREATE TABLE DISCOUNT_RULE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR2(50) NOT NULL UNIQUE,
    name NVARCHAR2(255) NOT NULL,
    discount_type VARCHAR2(20) NOT NULL, -- PERCENT, FIXED
    discount_value NUMBER(10, 2) NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL,
    description NVARCHAR2(500),
    is_active NUMBER(1) DEFAULT 1 NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_disc_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_disc_type CHECK (discount_type IN ('PERCENT', 'FIXED')),
    CONSTRAINT chk_disc_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_disc_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_disc_is_del ON DISCOUNT_RULE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៤. តារាងវិក្កយបត្រ (INVOICE)
-- ----------------------------------------------------------------------------
CREATE TABLE INVOICE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_no VARCHAR2(50) NOT NULL UNIQUE,
    enrollment_id NUMBER NOT NULL,
    academic_year_id NUMBER NOT NULL,
    billing_month VARCHAR2(7) NOT NULL, -- e.g. '2026-11'
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    subtotal NUMBER(12, 2) DEFAULT 0 NOT NULL,
    discount_id NUMBER,
    discount_amount NUMBER(12, 2) DEFAULT 0 NOT NULL,
    total_amount NUMBER(12, 2) DEFAULT 0 NOT NULL,
    paid_amount NUMBER(12, 2) DEFAULT 0 NOT NULL,
    balance_amount NUMBER(12, 2) DEFAULT 0 NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL,
    status VARCHAR2(20) DEFAULT 'UNPAID' NOT NULL, -- UNPAID, PARTIAL, PAID, CANCELLED
    cancellation_reason NVARCHAR2(500),
    cancelled_by NUMBER,
    cancelled_at TIMESTAMP,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_inv_enroll FOREIGN KEY (enrollment_id) REFERENCES ENROLLMENT(id),
    CONSTRAINT fk_inv_ayear FOREIGN KEY (academic_year_id) REFERENCES ACADEMIC_YEAR(id),
    CONSTRAINT fk_inv_disc FOREIGN KEY (discount_id) REFERENCES DISCOUNT_RULE(id) ON DELETE SET NULL,
    CONSTRAINT fk_inv_canc_by FOREIGN KEY (cancelled_by) REFERENCES SYS_USER(id) ON DELETE SET NULL,
    CONSTRAINT fk_inv_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_inv_status CHECK (status IN ('UNPAID', 'PARTIAL', 'PAID', 'CANCELLED')),
    CONSTRAINT chk_inv_is_del CHECK (is_deleted IN (0, 1))
);

-- Partial Unique Index លើ Oracle: ធានាថាសិស្សម្នាក់ក្នុងខែសិក្សាមួយ មិនអាចមានវិក្កយបត្រសកម្មស្ទួនឡើយ
CREATE UNIQUE INDEX uq_inv_active_enroll_month ON INVOICE(
    CASE WHEN is_deleted = 0 AND status != 'CANCELLED' THEN enrollment_id END,
    CASE WHEN is_deleted = 0 AND status != 'CANCELLED' THEN billing_month END
);

CREATE INDEX idx_inv_enroll ON INVOICE(enrollment_id);
CREATE INDEX idx_inv_month ON INVOICE(billing_month);
CREATE INDEX idx_inv_status ON INVOICE(status);
CREATE INDEX idx_inv_due_date ON INVOICE(due_date);
CREATE INDEX idx_inv_is_del ON INVOICE(is_deleted);

-- ----------------------------------------------------------------------------
-- ៥. តារាងបន្ទាត់វិក្កយបត្រ (INVOICE_LINE)
-- រចនាឡើងដើម្បីឱ្យថ្លៃឡានក្រុង និងថ្លៃមើលថែក្មេង (Bus & Daycare) អាចបន្ថែមបន្ទាត់បានក្នុង Step 11
-- ----------------------------------------------------------------------------
CREATE TABLE INVOICE_LINE (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    invoice_id NUMBER NOT NULL,
    fee_item_id NUMBER, -- Nullable so bus/daycare/custom items can exist without strict fee_item_id
    service_type VARCHAR2(50) DEFAULT 'TUITION' NOT NULL, -- TUITION, SERVICE, UNIFORM, BOOK, BUS, DAYCARE, OTHER
    reference_id NUMBER, -- Optional ID for Step 11 (e.g. bus_subscription_id, daycare_id)
    description NVARCHAR2(500) NOT NULL,
    quantity NUMBER(8, 2) DEFAULT 1 NOT NULL,
    unit_price NUMBER(12, 2) NOT NULL,
    amount NUMBER(12, 2) NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL,
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_invl_invoice FOREIGN KEY (invoice_id) REFERENCES INVOICE(id) ON DELETE CASCADE,
    CONSTRAINT fk_invl_fee_item FOREIGN KEY (fee_item_id) REFERENCES FEE_ITEM(id) ON DELETE SET NULL,
    CONSTRAINT fk_invl_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_invl_srv_type CHECK (service_type IN ('TUITION', 'SERVICE', 'UNIFORM', 'BOOK', 'BUS', 'DAYCARE', 'OTHER')),
    CONSTRAINT chk_invl_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_invl_invoice ON INVOICE_LINE(invoice_id);
CREATE INDEX idx_invl_fee_item ON INVOICE_LINE(fee_item_id);
CREATE INDEX idx_invl_srv_type ON INVOICE_LINE(service_type);

-- ----------------------------------------------------------------------------
-- ៦. តារាងការទូទាត់ប្រាក់ និងបង្កាន់ដៃ (PAYMENT)
-- ----------------------------------------------------------------------------
CREATE TABLE PAYMENT (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    receipt_no VARCHAR2(50) NOT NULL UNIQUE,
    invoice_id NUMBER NOT NULL,
    amount NUMBER(12, 2) NOT NULL,
    currency VARCHAR2(10) DEFAULT 'USD' NOT NULL,
    exchange_rate NUMBER(10, 2) DEFAULT 4100.00 NOT NULL,
    amount_khr NUMBER(15, 2),
    payment_method VARCHAR2(20) NOT NULL, -- CASH, BANK, QR
    paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    received_by NUMBER,
    note NVARCHAR2(500),
    branch_id NUMBER DEFAULT 1 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_by VARCHAR2(100) DEFAULT 'SYSTEM' NOT NULL,
    is_deleted NUMBER(1) DEFAULT 0 NOT NULL,
    CONSTRAINT fk_pay_invoice FOREIGN KEY (invoice_id) REFERENCES INVOICE(id),
    CONSTRAINT fk_pay_rec_by FOREIGN KEY (received_by) REFERENCES SYS_USER(id) ON DELETE SET NULL,
    CONSTRAINT fk_pay_branch FOREIGN KEY (branch_id) REFERENCES BRANCH(id),
    CONSTRAINT chk_pay_method CHECK (payment_method IN ('CASH', 'BANK', 'QR')),
    CONSTRAINT chk_pay_is_del CHECK (is_deleted IN (0, 1))
);

CREATE INDEX idx_pay_invoice ON PAYMENT(invoice_id);
CREATE INDEX idx_pay_method ON PAYMENT(payment_method);
CREATE INDEX idx_pay_paid_at ON PAYMENT(paid_at);
CREATE INDEX idx_pay_is_del ON PAYMENT(is_deleted);

-- ----------------------------------------------------------------------------
-- ៧. ទិន្នន័យដំបូងគំរូ (Seeded Default Data)
-- ----------------------------------------------------------------------------

-- អត្រាប្តូរប្រាក់បច្ចុប្បន្ន (Current Exchange Rate: 1 USD = 4,100 KHR)
INSERT INTO EXCHANGE_RATE (rate_date, usd_to_khr, branch_id)
VALUES (TRUNC(CURRENT_DATE), 4100.00, 1);

-- ប្រភេទថ្លៃសិក្សា និងសេវាកម្ម (Fee Items)
-- Grade 7 ID = 7 (ថ្នាក់ទី ៧)
INSERT INTO FEE_ITEM (code, name_km, name_en, fee_type, amount, currency, grade_id, frequency, is_active, branch_id)
VALUES ('FEE-TUI-G7', N'ថ្លៃសិក្សាប្រចាំខែ (ថ្នាក់ទី ៧)', 'Monthly Tuition (Grade 7)', 'TUITION', 60.00, 'USD', 7, 'MONTHLY', 1, 1);

INSERT INTO FEE_ITEM (code, name_km, name_en, fee_type, amount, currency, grade_id, frequency, is_active, branch_id)
VALUES ('FEE-SERV-ENG', N'ថ្លៃសិក្សាភាសាអង់គ្លេសបន្ថែម (English Program)', 'Intensive English Service', 'SERVICE', 20.00, 'USD', NULL, 'MONTHLY', 1, 1);

INSERT INTO FEE_ITEM (code, name_km, name_en, fee_type, amount, currency, grade_id, frequency, is_active, branch_id)
VALUES ('FEE-UNI-STD', N'ឯកសណ្ឋានសិស្សពេញលេញ (Uniform Set)', 'Full Student Uniform Set', 'UNIFORM', 25.00, 'USD', NULL, 'ONE_TIME', 1, 1);

INSERT INTO FEE_ITEM (code, name_km, name_en, fee_type, amount, currency, grade_id, frequency, is_active, branch_id)
VALUES ('FEE-BOOK-G7', N'សៀវភៅពុម្ព និងឯកសារសិក្សា (Textbooks & Material)', 'Grade 7 Textbooks', 'BOOK', 15.00, 'USD', 7, 'TERM', 1, 1);

-- ច្បាប់បញ្ចុះតម្លៃ (Discount Rules)
INSERT INTO DISCOUNT_RULE (code, name, discount_type, discount_value, currency, description, is_active, branch_id)
VALUES ('DISC-SIBLING-10', N'បញ្ចុះតម្លៃបងប្អូនបង្កើត ១០%', 'PERCENT', 10.00, 'USD', N'ការបញ្ចុះតម្លៃ ១០% សម្រាប់សិស្សដែលមានបងប្អូនរៀនជាមួយគ្នា', 1, 1);

INSERT INTO DISCOUNT_RULE (code, name, discount_type, discount_value, currency, description, is_active, branch_id)
VALUES ('DISC-SCHOLAR-50', N'អាហារូបករណ៍សិស្សឆ្នើម ៥០%', 'PERCENT', 50.00, 'USD', N'អាហារូបករណ៍ ៥០% សម្រាប់សិស្សឆ្នើមប្រចាំឆ្នាំ', 1, 1);

INSERT INTO DISCOUNT_RULE (code, name, discount_type, discount_value, currency, description, is_active, branch_id)
VALUES ('DISC-FIXED-20', N'ការលើកទឹកចិត្តពិសេស ២០ ដុល្លារ', 'FIXED', 20.00, 'USD', N'ការលើកទឹកចិត្តថេរ ២០ ដុល្លារ សម្រាប់គ្រួសារជួបការលំបាក', 1, 1);
