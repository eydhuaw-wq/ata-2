ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP NULL;

ALTER TABLE users DROP CHECK chk_users_status;
ALTER TABLE users ADD CONSTRAINT chk_users_status
    CHECK (account_status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'DELETED'));
