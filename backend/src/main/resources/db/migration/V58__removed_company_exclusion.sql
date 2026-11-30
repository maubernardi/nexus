-- Esclusioni di un'azienda tolte per una segnalazione (US-606), in sola aggiunta.
-- Togliere un'esclusione sposta la riga di ticket_company_blacklist qui, nella stessa transazione: l'esclusione attiva
-- sparisce (l'azienda torna tra le compatibili e si può escludere di nuovo), quella tolta resta con il motivo, l'autore
-- e l'istante dell'esclusione (excluded_*) e della rimozione (reason, created_at/created_by).
-- UPDATE, DELETE e TRUNCATE sono rifiutati da trigger, come per company_note.

CREATE TABLE removed_company_exclusion (
    id                bigint       NOT NULL,
    ticket_id         bigint       NOT NULL,
    company_id        bigint       NOT NULL,
    exclusion_reason  varchar(500),
    excluded_at       timestamptz  NOT NULL,
    excluded_by       varchar(100) NOT NULL,
    reason            varchar(500) NOT NULL,
    created_at        timestamptz  NOT NULL,
    created_by        varchar(100) NOT NULL,
    CONSTRAINT pk_removed_company_exclusion PRIMARY KEY (id),
    CONSTRAINT fk_removed_company_exclusion_ticket FOREIGN KEY (ticket_id) REFERENCES ticket (id),
    CONSTRAINT fk_removed_company_exclusion_company FOREIGN KEY (company_id) REFERENCES company (id),
    CONSTRAINT ck_removed_company_exclusion_reason CHECK (btrim(reason) <> ''),
    CONSTRAINT ck_removed_company_exclusion_order CHECK (created_at >= excluded_at)
);

CREATE INDEX ix_removed_company_exclusion_ticket ON removed_company_exclusion (ticket_id);
CREATE INDEX ix_removed_company_exclusion_company ON removed_company_exclusion (company_id);

CREATE FUNCTION removed_company_exclusion_reject_change() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'removed_company_exclusion è in sola aggiunta: % non consentito', TG_OP
        USING ERRCODE = 'integrity_constraint_violation';
END;
$$;

CREATE TRIGGER trg_removed_company_exclusion_no_update_delete
    BEFORE UPDATE OR DELETE ON removed_company_exclusion
    FOR EACH ROW EXECUTE FUNCTION removed_company_exclusion_reject_change();

CREATE TRIGGER trg_removed_company_exclusion_no_truncate
    BEFORE TRUNCATE ON removed_company_exclusion
    FOR EACH STATEMENT EXECUTE FUNCTION removed_company_exclusion_reject_change();
