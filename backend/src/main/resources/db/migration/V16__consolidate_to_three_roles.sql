UPDATE user_roles
SET role_id = (SELECT id FROM roles WHERE name = 'STAFF')
WHERE role_id IN (SELECT id FROM roles WHERE name = 'COMPANY');

DELETE FROM roles WHERE name IN ('ADMIN_DTP', 'COMPANY');
