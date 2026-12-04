-- US-1407: segnalazione collegata al tutoraggio (PO, 30/11 e 02/12). Nei progetti con tutoraggio e segnalazioni la
-- segnalazione inviata dal tutoraggio aperto, o già aperta quando lo stesso Tutor lo avvia, resta collegata anche dopo
-- la chiusura del tutoraggio (Q16). Il collegamento vale solo per lo stesso beneficiario e lo stesso progetto: lo
-- garantisce la chiave esterna composta. Solo additiva (A16).
ALTER TABLE tutoring
    ADD CONSTRAINT uq_tutoring_beneficiary_project UNIQUE (id, beneficiary_id, project_id);

ALTER TABLE ticket
    ADD COLUMN tutoring_id bigint,
    ADD CONSTRAINT fk_ticket_tutoring FOREIGN KEY (tutoring_id, beneficiary_id, project_id)
        REFERENCES tutoring (id, beneficiary_id, project_id);

CREATE INDEX ix_ticket_tutoring ON ticket (tutoring_id);
