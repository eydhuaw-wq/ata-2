CREATE TABLE customer_monthly_quantities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organization_id BIGINT NOT NULL,
    stat_year INT NOT NULL,
    stat_month INT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_monthly_quantity (organization_id, stat_year, stat_month),
    CONSTRAINT fk_customer_monthly_quantity_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT chk_customer_monthly_quantity_month CHECK (stat_month BETWEEN 1 AND 12),
    CONSTRAINT chk_customer_monthly_quantity_nonnegative CHECK (quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
