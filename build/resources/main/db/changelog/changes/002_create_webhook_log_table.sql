-- liquibase formatted sql

-- changeset leasing-gateway:002-1
CREATE TABLE IF NOT EXISTS webhook_log (
    id BIGSERIAL PRIMARY KEY,
    webhook_data JSONB NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- changeset leasing-gateway:002-2
CREATE INDEX IF NOT EXISTS idx_webhook_log_created_at ON webhook_log(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_webhook_log_event_type ON webhook_log((webhook_data->>'hook_type'));
CREATE INDEX IF NOT EXISTS idx_webhook_log_status ON webhook_log((webhook_data->>'status'));

-- changeset leasing-gateway:002-3
CREATE INDEX IF NOT EXISTS idx_webhook_log_gin ON webhook_log USING GIN (webhook_data jsonb_path_ops);

-- changeset leasing-gateway:002-4
-- Используем одинарные кавычки с экранированием
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS '
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
' language plpgsql;

-- changeset leasing-gateway:002-5
CREATE TRIGGER update_webhook_log_updated_at
    BEFORE UPDATE ON webhook_log
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();