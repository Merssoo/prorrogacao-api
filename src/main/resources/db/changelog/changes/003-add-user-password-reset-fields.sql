-- liquibase formatted sql

-- changeset emerson:add-user-password-reset-fields
ALTER TABLE users ADD COLUMN password_reset_code VARCHAR(6);
ALTER TABLE users ADD COLUMN password_reset_code_expires_at TIMESTAMP;
ALTER TABLE users ADD COLUMN password_reset_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN password_reset_blocked_until TIMESTAMP;
