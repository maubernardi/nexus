-- US-119: i ruoli con cui l'autore ha agito, nell'audit e nello storico delle aziende (PO, 30/11). Con i ruoli sommati
-- (US-117) il solo nome non basta: si registrano i ruoli dell'utente ammessi dall'operazione, tutti se sono più d'uno.
-- Facoltativi: gli eventi già registrati e quelli senza utente (controlli notturni, importazione) restano senza ruolo.
-- Solo additiva (A16): colonne nuove senza valore predefinito, nessuna riga riscritta.
ALTER TABLE audit_event ADD COLUMN actor_roles varchar(20)[];
ALTER TABLE audit_event ADD CONSTRAINT ck_audit_event_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0 AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar[]));

ALTER TABLE company_audit_event ADD COLUMN actor_roles varchar(20)[];
ALTER TABLE company_audit_event ADD CONSTRAINT ck_company_audit_event_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0 AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar[]));

-- esclusioni delle aziende per una segnalazione, che compaiono nello storico dell'azienda
ALTER TABLE ticket_company_blacklist ADD COLUMN actor_roles varchar(20)[];
ALTER TABLE ticket_company_blacklist ADD CONSTRAINT ck_ticket_company_blacklist_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0 AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar[]));

-- esclusione tolta (US-606): i ruoli di chi l'aveva messa, copiati come autore e istante, e di chi l'ha tolta
ALTER TABLE removed_company_exclusion ADD COLUMN excluded_by_roles varchar(20)[];
ALTER TABLE removed_company_exclusion ADD COLUMN actor_roles varchar(20)[];
ALTER TABLE removed_company_exclusion ADD CONSTRAINT ck_removed_company_exclusion_excluded_by_roles CHECK (
    excluded_by_roles IS NULL OR (cardinality(excluded_by_roles) > 0
    AND excluded_by_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar[]));
ALTER TABLE removed_company_exclusion ADD CONSTRAINT ck_removed_company_exclusion_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0 AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar[]));
