-- Mevcut veritabanında users, service_catalog ve event_areas için otomatik id.
-- Tables.sql ile sıfırdan kurulumda bu dosyayı çalıştırmayın.

CREATE SEQUENCE IF NOT EXISTS user_id_seq START 1;
CREATE SEQUENCE IF NOT EXISTS catalog_id_seq START 1;
CREATE SEQUENCE IF NOT EXISTS event_area_id_seq START 1;

SELECT setval(
    'user_id_seq',
    GREATEST(
        COALESCE((
            SELECT MAX(CAST(SUBSTRING(id FROM 2) AS INTEGER))
            FROM users
            WHERE id ~ '^U[0-9]+$'
        ), 0),
        1
    ),
    EXISTS (SELECT 1 FROM users WHERE id ~ '^U[0-9]+$')
);

SELECT setval(
    'catalog_id_seq',
    GREATEST(
        COALESCE((
            SELECT MAX(CAST(SUBSTRING(id FROM 2) AS INTEGER))
            FROM service_catalog
            WHERE id ~ '^C[0-9]+$'
        ), 0),
        1
    ),
    EXISTS (SELECT 1 FROM service_catalog WHERE id ~ '^C[0-9]+$')
);

SELECT setval(
    'event_area_id_seq',
    GREATEST(
        COALESCE((
            SELECT MAX(CAST(SUBSTRING(id FROM 2) AS INTEGER))
            FROM event_areas
            WHERE id ~ '^A[0-9]+$'
        ), 0),
        1
    ),
    EXISTS (SELECT 1 FROM event_areas WHERE id ~ '^A[0-9]+$')
);

ALTER TABLE users
    ALTER COLUMN id SET DEFAULT ('U' || LPAD(nextval('user_id_seq')::TEXT, 7, '0'));

ALTER TABLE service_catalog
    ALTER COLUMN id SET DEFAULT ('C' || LPAD(nextval('catalog_id_seq')::TEXT, 7, '0'));

ALTER TABLE event_areas
    ALTER COLUMN id SET DEFAULT ('A' || LPAD(nextval('event_area_id_seq')::TEXT, 7, '0'));
