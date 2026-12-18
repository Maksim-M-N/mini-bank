--liquibase formatted sql

--changeset maksim-m-n:003-create-transfers

CREATE TABLE transfers
(
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    amount          NUMERIC(19, 2)           NOT NULL CHECK (amount > 0),
    status          VARCHAR(32)              NOT NULL DEFAULT 'CREATED'
        CHECK (status IN ('CREATED', 'SUCCESS', 'FAILED')),
    comment         VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    from_account_id BIGINT                   NOT NULL,
    to_account_id   BIGINT                   NOT NULL,
    FOREIGN KEY (from_account_id) REFERENCES accounts (id),
    FOREIGN KEY (to_account_id) REFERENCES accounts (id),
    CONSTRAINT chk_different_accounts CHECK (from_account_id <> to_account_id)
);