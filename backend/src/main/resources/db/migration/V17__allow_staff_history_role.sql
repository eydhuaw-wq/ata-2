ALTER TABLE work_request_history DROP CHECK chk_work_request_history_role;
ALTER TABLE work_request_history ADD CONSTRAINT chk_work_request_history_role
    CHECK (actor_role IN ('CUSTOMER', 'COMPANY', 'STAFF'));
