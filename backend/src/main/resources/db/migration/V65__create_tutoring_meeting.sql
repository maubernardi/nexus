-- US-1404: diario degli incontri del tutoraggio (PO, 30/11). Solo incontri già fatti (la data non futura la controlla
-- il servizio, in ora italiana); data, tipologia (US-1402) e note obbligatorie. Un incontro si corregge finché il
-- tutoraggio è aperto e non si cancella (Q17). Le note sono dati delicati: mai nei log né nell'audit. Solo additiva (A16).
CREATE TABLE tutoring_meeting (
    id               bigint       NOT NULL,
    tutoring_id      bigint       NOT NULL,
    meeting_date     date         NOT NULL,
    meeting_type_id  bigint       NOT NULL,
    notes            text         NOT NULL,
    created_at       timestamptz  NOT NULL,
    created_by       varchar(100) NOT NULL,
    updated_at       timestamptz  NOT NULL,
    updated_by       varchar(100) NOT NULL,
    CONSTRAINT pk_tutoring_meeting PRIMARY KEY (id),
    CONSTRAINT fk_tutoring_meeting_tutoring FOREIGN KEY (tutoring_id) REFERENCES tutoring (id),
    CONSTRAINT fk_tutoring_meeting_type FOREIGN KEY (meeting_type_id) REFERENCES meeting_type (id),
    CONSTRAINT ck_tutoring_meeting_notes CHECK (btrim(notes) <> '' AND length(notes) <= 4000)
);

CREATE INDEX ix_tutoring_meeting_tutoring ON tutoring_meeting (tutoring_id, meeting_date);
CREATE INDEX ix_tutoring_meeting_type ON tutoring_meeting (meeting_type_id);
