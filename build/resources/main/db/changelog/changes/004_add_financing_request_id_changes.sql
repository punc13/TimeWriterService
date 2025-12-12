--liquibase formatted sql

--changeset leasing-gateway:004-1
ALTER TABLE specifications DROP CONSTRAINT IF EXISTS fk_specifications_financing_request CASCADE;
ALTER TABLE specifications DROP CONSTRAINT IF EXISTS fk_specifications_on_financing_request CASCADE;

--changeset leasing-gateway:004-2
ALTER TABLE financing_requests DROP CONSTRAINT IF EXISTS financing_requests_pkey CASCADE;
ALTER TABLE financing_requests RENAME COLUMN id TO primecord_id;

--changeset leasing-gateway:004-3
ALTER TABLE financing_requests ADD COLUMN id BIGSERIAL PRIMARY KEY;

--changeset leasing-gateway:004-4
ALTER TABLE financing_requests ADD CONSTRAINT uk_financing_requests_primecord_id UNIQUE (primecord_id);

--changeset leasing-gateway:004-5
CREATE INDEX idx_financing_requests_primecord_id ON financing_requests (primecord_id);

ALTER TABLE specifications DROP CONSTRAINT IF EXISTS fk_specifications_financing_request_id;
ALTER TABLE specifications DROP CONSTRAINT IF EXISTS fk_specifications_primecord_id;

ALTER TABLE specifications RENAME COLUMN financing_request_id TO financing_request_primecord_id;

ALTER TABLE specifications ADD COLUMN financing_request_id BIGINT;

UPDATE specifications s
SET financing_request_id = fr.id
FROM financing_requests fr
WHERE fr.primecord_id = s.financing_request_primecord_id;

ALTER TABLE specifications DROP COLUMN financing_request_primecord_id;

ALTER TABLE specifications
ADD CONSTRAINT fk_specifications_financing_request_id
FOREIGN KEY (financing_request_id)
REFERENCES financing_requests(id);