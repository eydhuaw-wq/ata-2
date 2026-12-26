ALTER TABLE work_requests
    ADD COLUMN quantity INT NOT NULL DEFAULT 0 AFTER revision_count;

CREATE INDEX idx_work_requests_input_date_quantity ON work_requests (input_date, quantity);
