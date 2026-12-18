--liquibase formatted sql

--changeset maksim-m-n:004-create-audit-events

CREATE TABLE audit_events
(
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_type     VARCHAR(100)             NOT NULL,
    entity_type    VARCHAR(100)             NOT NULL,
    entity_id      BIGINT,
    account_number VARCHAR(34),
    message        TEXT                     NOT NULL,
    success        BOOLEAN                  NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);