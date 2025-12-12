-- liquibase formatted sql

-- changeset leasing-gateway:003-1
ALTER TABLE webhook_log
ADD COLUMN IF NOT EXISTS record_type VARCHAR(50) NOT NULL DEFAULT 'NOTIFICATION';