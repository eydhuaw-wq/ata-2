ALTER TABLE work_requests
    ADD COLUMN desired_delivery_datetime TIMESTAMP(6) NULL AFTER desired_delivery_date;

UPDATE work_requests
SET desired_delivery_datetime = CASE
    WHEN desired_delivery_date IS NULL THEN NULL
    ELSE TIMESTAMP(desired_delivery_date, '09:00:00')
END;
