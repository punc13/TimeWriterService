--liquibase formatted sql

--changeset leasing-gateway:005-1
ALTER TABLE leasing_gateway.financing_requests
ADD COLUMN IF NOT EXISTS appeal_code VARCHAR(255) NOT NULL;