-- US-1405: chiusura del tutoraggio con l'esito, uguale per tutti i progetti (PO, 30/11): concluso, abbandono, inserito
-- al lavoro. Chiuso = con l'esito: le due colonne vanno insieme. Chiude il Tutor o il Coordinatore del progetto
-- (l'autore è nell'audit). Fino a V65 nessun tutoraggio si poteva chiudere. Solo additiva (A16).
ALTER TABLE tutoring
    ADD COLUMN outcome varchar(30),
    ADD CONSTRAINT ck_tutoring_outcome CHECK (outcome IN ('CONCLUDED', 'DROPPED_OUT', 'EMPLOYED')),
    ADD CONSTRAINT ck_tutoring_closed_outcome CHECK ((closed_at IS NULL) = (outcome IS NULL));
