-- liquibase formatted sql

-- changeset leasing-gateway:001-1
CREATE SCHEMA IF NOT EXISTS leasing_gateway;

-- changeset leasing-gateway:001-2
SET search_path TO leasing_gateway, public;

-- changeset leasing-gateway:001-3
CREATE TABLE IF NOT EXISTS leasing_gateway.vendors (
    id BIGSERIAL PRIMARY KEY,
    inn VARCHAR(12) NOT NULL UNIQUE
);

-- changeset leasing-gateway:001-4
CREATE TABLE IF NOT EXISTS leasing_gateway.payment_schedules (
    id BIGSERIAL PRIMARY KEY,
    type INTEGER NOT NULL
);

-- changeset leasing-gateway:001-5
CREATE TABLE IF NOT EXISTS leasing_gateway.requirements (
    id BIGSERIAL PRIMARY KEY,
    prepayment_percent DECIMAL(5,2) NOT NULL,
    leasing_period INTEGER NOT NULL,
    payment_schedule_id BIGINT NOT NULL,
    area_operation VARCHAR(10) NOT NULL,
    CONSTRAINT fk_requirements_payment_schedule
        FOREIGN KEY (payment_schedule_id) REFERENCES leasing_gateway.payment_schedules(id)
);

-- changeset leasing-gateway:001-6
CREATE TABLE IF NOT EXISTS leasing_gateway.lessees (
    id BIGSERIAL PRIMARY KEY,
    inn VARCHAR(12) NOT NULL UNIQUE,
    qty_vehicle_owned INTEGER NOT NULL,
    amount_monthly_revenue DECIMAL(15,2),
    qty_realestate_owned INTEGER,
    type INTEGER NOT NULL
);

-- changeset leasing-gateway:001-7
CREATE TABLE IF NOT EXISTS leasing_gateway.item_prices (
    id BIGSERIAL PRIMARY KEY,
    full_price DECIMAL(15,2) NOT NULL
);

-- changeset leasing-gateway:001-8
CREATE TABLE IF NOT EXISTS leasing_gateway.item_characteristics (
    id BIGSERIAL PRIMARY KEY,
    length DECIMAL(10,2),
    engine_power DECIMAL(10,2)
);

-- changeset leasing-gateway:001-9
CREATE TABLE IF NOT EXISTS leasing_gateway.deliveries (
    id BIGSERIAL PRIMARY KEY,
    duedays INTEGER NOT NULL
);

-- changeset leasing-gateway:001-10
CREATE TABLE IF NOT EXISTS leasing_gateway.financing_requests (
    id VARCHAR(36) PRIMARY KEY,
    vendor_id BIGINT NOT NULL,
    requirement_id BIGINT NOT NULL,
    lessee_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_financing_requests_vendor
        FOREIGN KEY (vendor_id) REFERENCES leasing_gateway.vendors(id),
    CONSTRAINT fk_financing_requests_requirement
        FOREIGN KEY (requirement_id) REFERENCES leasing_gateway.requirements(id),
    CONSTRAINT fk_financing_requests_lessee
        FOREIGN KEY (lessee_id) REFERENCES leasing_gateway.lessees(id)
);

-- changeset leasing-gateway:001-11
CREATE TABLE IF NOT EXISTS leasing_gateway.specifications (
    id BIGSERIAL PRIMARY KEY,
    financing_request_id VARCHAR(36) NOT NULL,
    item_brand VARCHAR(100) NOT NULL,
    item_model VARCHAR(100) NOT NULL,
    item_category VARCHAR(100) NOT NULL,
    item_type_code VARCHAR(50) NOT NULL,
    item_manufacture_year INTEGER NOT NULL,
    item_condition BOOLEAN NOT NULL,
    item_in_stock BOOLEAN,
    item_price_id BIGINT NOT NULL,
    item_characteristics_id BIGINT,
    delivery_id BIGINT,
    CONSTRAINT fk_specifications_financing_request
        FOREIGN KEY (financing_request_id) REFERENCES leasing_gateway.financing_requests(id),
    CONSTRAINT fk_specifications_item_price
        FOREIGN KEY (item_price_id) REFERENCES leasing_gateway.item_prices(id),
    CONSTRAINT fk_specifications_item_characteristics
        FOREIGN KEY (item_characteristics_id) REFERENCES leasing_gateway.item_characteristics(id),
    CONSTRAINT fk_specifications_delivery
        FOREIGN KEY (delivery_id) REFERENCES leasing_gateway.deliveries(id)
);

-- changeset leasing-gateway:001-12
CREATE INDEX IF NOT EXISTS idx_financing_requests_created_at ON leasing_gateway.financing_requests(created_at);

-- changeset leasing-gateway:001-13
CREATE INDEX IF NOT EXISTS idx_specifications_financing_request_id ON leasing_gateway.specifications(financing_request_id);

-- changeset leasing-gateway:001-14
CREATE INDEX IF NOT EXISTS idx_specifications_item_brand_model ON leasing_gateway.specifications(item_brand, item_model);

-- changeset leasing-gateway:001-15
CREATE INDEX IF NOT EXISTS idx_vendors_inn ON leasing_gateway.vendors(inn);

-- changeset leasing-gateway:001-16
CREATE INDEX IF NOT EXISTS idx_lessees_inn ON leasing_gateway.lessees(inn);


ALTER TABLE financing_requests ADD CONSTRAINT FK_FINANCING_REQUESTS_ON_LESSEE FOREIGN KEY (lessee_id) REFERENCES lessees (id);

ALTER TABLE financing_requests ADD CONSTRAINT FK_FINANCING_REQUESTS_ON_REQUIREMENT FOREIGN KEY (requirement_id) REFERENCES requirements (id);

ALTER TABLE financing_requests ADD CONSTRAINT FK_FINANCING_REQUESTS_ON_VENDOR FOREIGN KEY (vendor_id) REFERENCES vendors (id);

ALTER TABLE requirements ADD CONSTRAINT FK_REQUIREMENTS_ON_PAYMENT_SCHEDULE FOREIGN KEY (payment_schedule_id) REFERENCES payment_schedules (id);

ALTER TABLE specifications ADD CONSTRAINT FK_SPECIFICATIONS_ON_DELIVERY FOREIGN KEY (delivery_id) REFERENCES deliveries (id);

ALTER TABLE specifications ADD CONSTRAINT FK_SPECIFICATIONS_ON_FINANCING_REQUEST FOREIGN KEY (financing_request_id) REFERENCES financing_requests (id);

ALTER TABLE specifications ADD CONSTRAINT FK_SPECIFICATIONS_ON_ITEM_CHARACTERISTICS FOREIGN KEY (item_characteristics_id) REFERENCES item_characteristics (id);

ALTER TABLE specifications ADD CONSTRAINT FK_SPECIFICATIONS_ON_ITEM_PRICE FOREIGN KEY (item_price_id) REFERENCES item_prices (id);