-- US-1410: il ruolo Supervisore (PO, 09/12), che scarica i report quantitativi dei suoi progetti senza vedere le
-- persone. Il ruolo si aggiunge in fondo all'ordine fisso TUTOR, CALL_CENTER, ADMIN (US-117): gli array salvati restano
-- in ordine. I vincoli si ricreano con lo stesso nome; le righe di oggi li rispettano già.

ALTER TABLE app_user DROP CONSTRAINT ck_app_user_roles;
ALTER TABLE app_user ADD CONSTRAINT ck_app_user_roles CHECK (
    cardinality(roles) >= 1
    AND roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar(20)[]
    AND cardinality(roles) = ('TUTOR' = ANY (roles))::int + ('CALL_CENTER' = ANY (roles))::int
                             + ('ADMIN' = ANY (roles))::int + ('SUPERVISOR' = ANY (roles))::int
);

-- i ruoli con cui l'autore ha agito (US-119): anche il Supervisore agisce, per esempio cambiando la propria email
ALTER TABLE audit_event DROP CONSTRAINT ck_audit_event_actor_roles;
ALTER TABLE audit_event ADD CONSTRAINT ck_audit_event_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0
        AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar[]));

ALTER TABLE company_audit_event DROP CONSTRAINT ck_company_audit_event_actor_roles;
ALTER TABLE company_audit_event ADD CONSTRAINT ck_company_audit_event_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0
        AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar[]));

ALTER TABLE ticket_company_blacklist DROP CONSTRAINT ck_ticket_company_blacklist_actor_roles;
ALTER TABLE ticket_company_blacklist ADD CONSTRAINT ck_ticket_company_blacklist_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0
        AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar[]));

ALTER TABLE removed_company_exclusion DROP CONSTRAINT ck_removed_company_exclusion_excluded_by_roles;
ALTER TABLE removed_company_exclusion ADD CONSTRAINT ck_removed_company_exclusion_excluded_by_roles CHECK (
    excluded_by_roles IS NULL OR (cardinality(excluded_by_roles) > 0
    AND excluded_by_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar[]));
ALTER TABLE removed_company_exclusion DROP CONSTRAINT ck_removed_company_exclusion_actor_roles;
ALTER TABLE removed_company_exclusion ADD CONSTRAINT ck_removed_company_exclusion_actor_roles CHECK (actor_roles IS NULL
    OR (cardinality(actor_roles) > 0
        AND actor_roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN', 'SUPERVISOR']::varchar[]));

-- I progetti del Supervisore, a parte da quelli del Tutor (user_project): da user_project dipende la visibilità di
-- segnalazioni e beneficiari, che il Supervisore non deve avere.
CREATE TABLE supervisor_project (
    user_id     bigint       NOT NULL,
    project_id  bigint       NOT NULL,
    created_at  timestamptz  NOT NULL,
    created_by  varchar(100) NOT NULL,
    CONSTRAINT pk_supervisor_project PRIMARY KEY (user_id, project_id),
    CONSTRAINT fk_supervisor_project_user FOREIGN KEY (user_id) REFERENCES app_user (id),
    CONSTRAINT fk_supervisor_project_project FOREIGN KEY (project_id) REFERENCES project (id)
);

CREATE INDEX ix_supervisor_project_project ON supervisor_project (project_id);
