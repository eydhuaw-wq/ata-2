ALTER TABLE work_requests
    ADD COLUMN request_code VARCHAR(30) NULL AFTER requested_by,
    ADD COLUMN entered_at DATE NULL AFTER request_code,
    ADD COLUMN department VARCHAR(150) NULL AFTER entered_at,
    ADD COLUMN delivery_format VARCHAR(20) NULL AFTER department,
    ADD COLUMN assignee_name VARCHAR(150) NULL AFTER delivery_format,
    ADD COLUMN jp VARCHAR(150) NULL AFTER assignee_name,
    ADD COLUMN op VARCHAR(150) NULL AFTER jp,
    ADD COLUMN processing_content TEXT NULL AFTER op,
    ADD INDEX idx_work_requests_request_code (request_code);

UPDATE work_requests
SET request_code = CONCAT('WR-', LPAD(CAST(id AS CHAR), 5, '0')),
    entered_at = COALESCE(entered_at, CAST(created_at AS DATE));
