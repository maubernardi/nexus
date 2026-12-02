-- US-1403: tutoraggio di un beneficiario (PO, 30/11). Il Tutor lo avvia in un suo progetto con il tutoraggio acceso
-- (US-1401); il diario degli incontri arriva con US-1404, la chiusura con l'esito con US-1405. Un solo tutoraggio aperto
-- per beneficiario, anche con due avvii nello stesso istante; un tutoraggio chiuso non si riapre (ogni avvio è nuovo).
-- Solo additiva (A16).
CREATE TABLE tutoring (
    id              bigint       NOT NULL,
    beneficiary_id  bigint       NOT NULL,
    project_id      bigint       NOT NULL,
    tutor_id        bigint       NOT NULL,
    started_at      timestamptz  NOT NULL,
    closed_at       timestamptz,
    created_at      timestamptz  NOT NULL,
    created_by      varchar(100) NOT NULL,
    updated_at      timestamptz  NOT NULL,
    updated_by      varchar(100) NOT NULL,
    CONSTRAINT pk_tutoring PRIMARY KEY (id),
    CONSTRAINT fk_tutoring_beneficiary FOREIGN KEY (beneficiary_id) REFERENCES beneficiary (id),
    CONSTRAINT fk_tutoring_project FOREIGN KEY (project_id) REFERENCES project (id),
    CONSTRAINT fk_tutoring_tutor FOREIGN KEY (tutor_id) REFERENCES app_user (id),
    CONSTRAINT ck_tutoring_dates CHECK (closed_at IS NULL OR closed_at >= started_at)
);

CREATE UNIQUE INDEX uq_tutoring_open_beneficiary ON tutoring (beneficiary_id) WHERE closed_at IS NULL;
CREATE INDEX ix_tutoring_beneficiary ON tutoring (beneficiary_id);
CREATE INDEX ix_tutoring_tutor ON tutoring (tutor_id);
CREATE INDEX ix_tutoring_project ON tutoring (project_id);
