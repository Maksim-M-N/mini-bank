--liquibase formatted sql

--changeset maksim-m-n:002-create-accounts

CREATE TABLE accounts
(
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_number VARCHAR(34)              NOT NULL UNIQUE,
    currency       VARCHAR(3)               NOT NULL CHECK (currency IN ('RUB', 'USD', 'EUR')),
    status         VARCHAR(32)              NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED')),
    balance        NUMERIC(19, 2)           NOT NULL DEFAULT 0 CHECK ( balance >= 0 ),
    opened_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at      TIMESTAMP WITH TIME ZONE,
    client_id      BIGINT                   NOT NULL,
    FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT chk_closed_after_opened CHECK (closed_at IS NULL OR closed_at >= opened_at),
    CONSTRAINT chk_account_closed_status
        CHECK (
            (status = 'CLOSED' AND closed_at IS NOT NULL)
                OR
            (status <> 'CLOSED' AND closed_at IS NULL)
            )
);