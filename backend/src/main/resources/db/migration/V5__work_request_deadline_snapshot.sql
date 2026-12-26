ALTER TABLE work_requests
    ADD COLUMN original_deadline DATE NULL AFTER deadline;

UPDATE work_requests
SET original_deadline = deadline
WHERE original_deadline IS NULL;
