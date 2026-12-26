CREATE TABLE organizations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    organization_type VARCHAR(20) NOT NULL,
    department_contact VARCHAR(150),
    email VARCHAR(254),
    phone VARCHAR(40),
    address VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_organizations_type (organization_type),
    CONSTRAINT chk_organizations_type CHECK (organization_type IN ('CUSTOMER', 'PROVIDER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organization_id BIGINT,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    INDEX idx_users_organization (organization_id),
    CONSTRAINT fk_users_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT chk_users_status CHECK (account_status IN ('ACTIVE', 'INACTIVE', 'LOCKED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(40) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    INDEX idx_user_roles_role (role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE staff_categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_code VARCHAR(40) NOT NULL,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_staff_categories_code (category_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_staff_categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    staff_category_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_staff_categories_pair (user_id, staff_category_id),
    INDEX idx_user_staff_categories_category (staff_category_id),
    CONSTRAINT fk_user_staff_categories_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_staff_categories_category FOREIGN KEY (staff_category_id) REFERENCES staff_categories (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organization_id BIGINT NOT NULL,
    requested_by BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    deadline DATE,
    revision_count INT NOT NULL DEFAULT 0,
    estimated_hours DECIMAL(8,2),
    confirmed_hours DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_requests_organization_status (organization_id, status),
    INDEX idx_work_requests_requested_by (requested_by),
    INDEX idx_work_requests_deadline (deadline),
    CONSTRAINT fk_work_requests_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_work_requests_user FOREIGN KEY (requested_by) REFERENCES users (id),
    CONSTRAINT chk_work_requests_status CHECK (status IN ('SUBMITTED', 'ACCEPTED', 'IN_PROGRESS', 'REVIEWING', 'DELIVERED', 'REVISION_REQUESTED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_work_requests_hours CHECK (estimated_hours IS NULL OR estimated_hours >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_request_revisions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    revised_by BIGINT NOT NULL,
    revision_number INT NOT NULL,
    changed_fields TEXT NOT NULL,
    comment VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_request_revisions_number (work_request_id, revision_number),
    CONSTRAINT fk_work_request_revisions_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_request_revisions_user FOREIGN KEY (revised_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_request_staff (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    staff_id BIGINT NOT NULL,
    assigned_by BIGINT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_request_staff_pair (work_request_id, staff_id),
    INDEX idx_work_request_staff_staff (staff_id),
    CONSTRAINT fk_work_request_staff_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_request_staff_user FOREIGN KEY (staff_id) REFERENCES users (id),
    CONSTRAINT fk_work_request_staff_assigner FOREIGN KEY (assigned_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_estimates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    estimated_by BIGINT NOT NULL,
    estimated_hours DECIMAL(8,2) NOT NULL,
    notes VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_estimates_request (work_request_id),
    CONSTRAINT fk_work_estimates_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_estimates_user FOREIGN KEY (estimated_by) REFERENCES users (id),
    CONSTRAINT chk_work_estimates_hours CHECK (estimated_hours >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    changed_by BIGINT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    comment VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_status_history_request (work_request_id, created_at),
    CONSTRAINT fk_work_status_history_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_status_history_user FOREIGN KEY (changed_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_request_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    actor_id BIGINT,
    event_type VARCHAR(40) NOT NULL,
    payload TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_request_events_request (work_request_id, created_at),
    CONSTRAINT fk_work_request_events_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_request_events_actor FOREIGN KEY (actor_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE deliverables (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    recorded_by BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    file_format VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_deliverables_request (work_request_id),
    CONSTRAINT fk_deliverables_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_deliverables_user FOREIGN KEY (recorded_by) REFERENCES users (id),
    CONSTRAINT chk_deliverables_format CHECK (file_format IN ('PDF', 'MP4', 'DOCX', 'XLSX', 'PPTX', 'AI', 'PSD', 'JPG', 'PNG', 'OTHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE time_entries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    hours DECIMAL(8,2) NOT NULL,
    description VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_time_entries_request_date (work_request_id, work_date),
    INDEX idx_time_entries_user_date (user_id, work_date),
    CONSTRAINT fk_time_entries_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_time_entries_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT chk_time_entries_hours CHECK (hours > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE work_hour_confirmations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    work_request_id BIGINT NOT NULL,
    confirmed_by BIGINT NOT NULL,
    hours DECIMAL(8,2) NOT NULL,
    confirmation_type VARCHAR(20) NOT NULL,
    note VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_work_hour_confirmations_request (work_request_id, created_at),
    CONSTRAINT fk_work_hour_confirmations_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT fk_work_hour_confirmations_user FOREIGN KEY (confirmed_by) REFERENCES users (id),
    CONSTRAINT chk_work_hour_confirmations_type CHECK (confirmation_type IN ('INITIAL', 'ADJUSTMENT')),
    CONSTRAINT chk_work_hour_confirmations_hours CHECK (hours >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE monthly_capacities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    capacity_month DATE NOT NULL,
    staff_count INT NOT NULL,
    hours_per_person DECIMAL(8,2) NOT NULL DEFAULT 160.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_monthly_capacities_month (capacity_month),
    CONSTRAINT chk_monthly_capacities_staff_count CHECK (staff_count >= 0),
    CONSTRAINT chk_monthly_capacities_hours CHECK (hours_per_person > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    work_request_id BIGINT,
    notification_type VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_notifications_unread (user_id, is_read, created_at),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_notifications_request FOREIGN KEY (work_request_id) REFERENCES work_requests (id),
    CONSTRAINT chk_notifications_type CHECK (notification_type IN ('NEW_REQUEST', 'STATUS_CHANGED', 'NEW_REVISION', 'DELIVERABLE_RECORDED', 'HOURS_CONFIRMED', 'HOURS_ADJUSTED', 'COMMENTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'System administrator'),
    ('CUSTOMER', 'Customer organization user'),
    ('STAFF', 'Provider staff member');

INSERT INTO staff_categories (category_code, name) VALUES
    ('JAPANESE', 'Japanese'),
    ('TECHNICAL', 'Technical');