--liquibase formatted sql

--changeset maksim-m-n:005-create-accounts-indexes
CREATE INDEX idx_accounts_client_id
    ON accounts (client_id);

--rollback DROP INDEX idx_accounts_client_id;

--changeset maksim-m-n:005-create-transfers-indexes
CREATE INDEX idx_transfers_from_account_id
    ON transfers (from_account_id);

CREATE INDEX idx_transfers_to_account_id
    ON transfers (to_account_id);

--rollback DROP INDEX idx_transfers_to_account_id;
--rollback DROP INDEX idx_transfers_from_account_id;

--changeset maksim-m-n:005-create-audit-events-indexes
CREATE INDEX idx_audit_events_created_at
    ON audit_events (created_at DESC);

CREATE INDEX idx_audit_events_account_number_created_at
    ON audit_events (account_number, created_at DESC);

CREATE INDEX idx_audit_events_event_type_created_at
    ON audit_events (event_type, created_at DESC);

CREATE INDEX idx_audit_events_failed_created_at
    ON audit_events (created_at DESC)
    WHERE success = false;

--rollback DROP INDEX idx_audit_events_failed_created_at;
--rollback DROP INDEX idx_audit_events_event_type_created_at;
--rollback DROP INDEX idx_audit_events_account_number_created_at;
--rollback DROP INDEX idx_audit_events_created_at;




