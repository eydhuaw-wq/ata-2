ALTER TABLE organizations
    ADD COLUMN company_code VARCHAR(40) NULL,
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN deleted_at TIMESTAMP NULL;

ALTER TABLE organizations
    ADD CONSTRAINT uk_organizations_company_code UNIQUE (company_code);

INSERT INTO roles (name, description)
SELECT 'ADMIN_DTP', 'Admin DTP'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ADMIN_DTP');
