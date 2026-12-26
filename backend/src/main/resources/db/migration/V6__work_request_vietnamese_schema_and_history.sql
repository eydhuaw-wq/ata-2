ALTER TABLE users
    ADD COLUMN username VARCHAR(100) NULL AFTER email,
    ADD UNIQUE KEY uk_users_username (username);

UPDATE users
SET username = LOWER(SUBSTRING_INDEX(email, '@', 1))
WHERE username IS NULL;

-- Resolve possible username collisions on existing accounts deterministically.
SET @rn = 0;
UPDATE users u
JOIN (
    SELECT id, username,
           CASE WHEN ROW_NUMBER() OVER (PARTITION BY username ORDER BY id) = 1
                THEN username
                ELSE CONCAT(username, '-', id)
           END AS resolved_username
    FROM users
) r ON r.id = u.id
SET u.username = r.resolved_username
WHERE u.username <> r.resolved_username;

ALTER TABLE users
    MODIFY COLUMN username VARCHAR(100) NOT NULL;

ALTER TABLE work_requests
    ADD COLUMN st1 VARCHAR(100) NULL AFTER requested_by,
    ADD COLUMN input_date DATE NULL AFTER st1,
    ADD COLUMN project_management_number VARCHAR(100) NULL AFTER input_date,
    ADD COLUMN business_division_name VARCHAR(150) NULL AFTER project_management_number,
    ADD COLUMN department_contact_person VARCHAR(150) NULL AFTER business_division_name,
    ADD COLUMN project_name VARCHAR(200) NULL AFTER department_contact_person,
    ADD COLUMN work_content TEXT NULL AFTER project_name,
    ADD COLUMN file_type VARCHAR(20) NULL AFTER work_content,
    ADD COLUMN desired_delivery_date DATE NULL AFTER file_type,
    ADD COLUMN remarks TEXT NULL AFTER desired_delivery_date,
    ADD COLUMN progress_status VARCHAR(30) NULL AFTER remarks,
    ADD COLUMN company_input_date DATE NULL AFTER progress_status,
    ADD COLUMN jp_hours DECIMAL(8,2) NULL AFTER company_input_date,
    ADD COLUMN op_hours DECIMAL(8,2) NULL AFTER jp_hours,
    ADD COLUMN actual_work_hours DECIMAL(8,2) NOT NULL DEFAULT 0.00 AFTER estimated_hours,
    ADD COLUMN created_by BIGINT NULL AFTER revision_count,
    ADD COLUMN updated_by BIGINT NULL AFTER created_by,
    ADD INDEX idx_work_requests_project_number (project_management_number),
    ADD INDEX idx_work_requests_input_date (input_date),
    ADD INDEX idx_work_requests_desired_delivery_date (desired_delivery_date),
    ADD CONSTRAINT fk_work_requests_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    ADD CONSTRAINT fk_work_requests_updated_by FOREIGN KEY (updated_by) REFERENCES users (id);

UPDATE work_requests
SET input_date = COALESCE(entered_at, CAST(created_at AS DATE)),
    project_management_number = COALESCE(request_code, CONCAT('WR-', LPAD(CAST(id AS CHAR), 5, '0'))),
    business_division_name = department,
    department_contact_person = assignee_name,
    project_name = title,
    work_content = description,
    file_type = CASE WHEN delivery_format IS NULL THEN NULL ELSE delivery_format END,
    desired_delivery_date = COALESCE(deadline, original_deadline),
    remarks = note,
    progress_status = status,
    company_input_date = CAST(updated_at AS DATE),
    actual_work_hours = confirmed_hours,
    created_by = COALESCE(created_by, requested_by),
    updated_by = COALESCE(updated_by, requested_by);

CREATE TABLE work_request_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    actor_user_id BIGINT NOT NULL,
    actor_role VARCHAR(20) NOT NULL,
    action_type VARCHAR(30) NOT NULL,
    input_date DATE NULL,
    desired_delivery_date DATE NULL,
    progress_status VARCHAR(30) NULL,
    estimated_hours DECIMAL(8,2) NULL,
    actual_work_hours DECIMAL(8,2) NULL,
    jp_hours DECIMAL(8,2) NULL,
    op_hours DECIMAL(8,2) NULL,
    assignee_name VARCHAR(150) NULL,
    changed_fields TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_request_history_request_created (work_request_id, created_at),
    INDEX idx_work_request_history_role (actor_role),
    CONSTRAINT fk_work_request_history_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id) ON DELETE CASCADE,
    CONSTRAINT fk_work_request_history_actor FOREIGN KEY (actor_user_id) REFERENCES users (id),
    CONSTRAINT chk_work_request_history_role CHECK (actor_role IN ('CUSTOMER', 'COMPANY')),
    CONSTRAINT chk_work_request_history_action CHECK (action_type IN ('CREATE', 'UPDATE', 'STATUS_UPDATE', 'PROCESS_UPDATE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
