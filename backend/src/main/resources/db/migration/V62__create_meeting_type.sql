-- US-1402: tipologie di incontro del diario del tutoraggio (PO, 30/11). Catalogo dell'ADMIN come gli altri (US-106);
-- ogni progetto con il tutoraggio ammette le sue tipologie, come i tipi di tirocinio per progetto (US-115).
-- «Pregresso» (codice PREGRESSO) riassume gli incontri fatti prima di NEXUS: c'è sempre in tutti i progetti con il
-- tutoraggio senza righe in project_meeting_type, e non si disattiva (controllo nel servizio). Solo additiva (A16).
CREATE TABLE meeting_type (
    id          bigint       NOT NULL,
    code        varchar(60)  NOT NULL,
    name        varchar(200) NOT NULL,
    active      boolean      NOT NULL DEFAULT true,
    created_at  timestamptz  NOT NULL,
    created_by  varchar(100) NOT NULL,
    updated_at  timestamptz  NOT NULL,
    updated_by  varchar(100) NOT NULL,
    CONSTRAINT pk_meeting_type PRIMARY KEY (id),
    CONSTRAINT uq_meeting_type_code UNIQUE (code),
    CONSTRAINT ck_meeting_type_code CHECK (code ~ '^[A-Z0-9_]+$'),
    CONSTRAINT ck_meeting_type_name CHECK (btrim(name) <> '')
);

CREATE UNIQUE INDEX uq_meeting_type_active_name ON meeting_type (lower(name)) WHERE active;

-- l'unica voce di tutti gli ambienti: le tipologie dei progetti le inserisce l'ADMIN dai Cataloghi
INSERT INTO meeting_type (id, code, name, active, created_at, created_by, updated_at, updated_by) VALUES
    (893700000000000541, 'PREGRESSO', 'Pregresso', true, now(), 'system', now(), 'system')
ON CONFLICT (code) DO NOTHING;

-- Tipologie ammesse da un progetto, oltre a «Pregresso».
CREATE TABLE project_meeting_type (
    project_id       bigint NOT NULL,
    meeting_type_id  bigint NOT NULL,
    CONSTRAINT pk_project_meeting_type PRIMARY KEY (project_id, meeting_type_id),
    CONSTRAINT fk_project_meeting_type_project FOREIGN KEY (project_id) REFERENCES project (id),
    CONSTRAINT fk_project_meeting_type_type FOREIGN KEY (meeting_type_id) REFERENCES meeting_type (id)
);

CREATE INDEX ix_project_meeting_type_type ON project_meeting_type (meeting_type_id);
