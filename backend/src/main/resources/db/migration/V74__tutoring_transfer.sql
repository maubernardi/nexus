-- US-1409: spostamento della presa in carico tra Tutor (PO, 30/11, 09/12 e 17/12). Si chiude sempre con l'esito
-- «Spostato a un altro Tutor» e ne parte una nuova sul nuovo Tutor dalla stessa data, collegata a quella di prima: il
-- nuovo Tutor ne legge le note. Una presa in carico nasce al più da uno spostamento. L'avviso al nuovo Tutor è legato
-- alla presa in carico nuova: porta alla scheda del beneficiario, con il progetto e la data. Solo additiva (A16): gli spostamenti di prima hanno cambiato solo il Tutor e restano così.

ALTER TABLE tutoring DROP CONSTRAINT ck_tutoring_outcome;
ALTER TABLE tutoring
    ADD CONSTRAINT ck_tutoring_outcome CHECK (outcome IN ('CONCLUDED', 'DROPPED_OUT', 'EMPLOYED', 'TRANSFERRED')),
    ADD COLUMN transferred_from_id bigint,
    ADD CONSTRAINT fk_tutoring_transferred_from FOREIGN KEY (transferred_from_id) REFERENCES tutoring (id),
    ADD CONSTRAINT uq_tutoring_transferred_from UNIQUE (transferred_from_id);

ALTER TABLE notification
    ADD COLUMN tutoring_id bigint,
    ADD CONSTRAINT fk_notification_tutoring FOREIGN KEY (tutoring_id) REFERENCES tutoring (id);
