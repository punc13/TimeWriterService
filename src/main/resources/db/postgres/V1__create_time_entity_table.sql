CREATE TABLE time_service.time_store (
    id BIGINT PRIMARY KEY,
    times timestamptz[]
);

INSERT INTO time_service.time_store (id, times)
SELECT 1, '{}'
WHERE NOT EXISTS (SELECT 1 FROM time_service.time_store WHERE id = 1);