ALTER TABLE notifications
    ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE AFTER is_read,
    ADD COLUMN deleted_at TIMESTAMP NULL DEFAULT NULL AFTER read_at,
    ADD INDEX idx_notifications_user_deleted_created (user_id, is_deleted, created_at),
    ADD INDEX idx_notifications_deleted_at (deleted_at);
