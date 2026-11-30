ALTER TABLE service_requests
    ADD COLUMN address varchar(200) NOT NULL DEFAULT '',
    ADD COLUMN work_scope varchar(60) DEFAULT 'Локальна робота',
    ADD COLUMN desired_at timestamp,
    ADD COLUMN brigade varchar(100),
    ADD COLUMN status varchar(20) NOT NULL DEFAULT 'NEW'
        CHECK (status IN ('NEW', 'PLANNED', 'DONE'));
