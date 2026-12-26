INSERT INTO roles (name, description)
SELECT 'COMPANY', 'Công ty tiếp nhận và xử lý yêu cầu'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'COMPANY');

ALTER TABLE work_requests
    ADD COLUMN note VARCHAR(1000) NULL AFTER processing_content,
    ADD UNIQUE KEY uk_work_requests_request_code (request_code);

CREATE TABLE work_list_options (
    id BIGINT NOT NULL AUTO_INCREMENT,
    option_type VARCHAR(10) NOT NULL,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_list_option (option_type, code),
    INDEX idx_work_list_options_active (option_type, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO work_list_options (option_type, code, name, active) VALUES
    ('OP', 'OP01', 'OP01', TRUE),
    ('OP', 'OP02', 'OP02', TRUE),
    ('OP', 'OP03', 'OP03', TRUE),
    ('OP', 'OP04', 'OP04', TRUE),
    ('JP', 'JP01', 'JP01', TRUE),
    ('JP', 'JP02', 'JP02', TRUE),
    ('JP', 'JP03', 'JP03', TRUE),
    ('JP', 'JP04', 'JP04', TRUE);
