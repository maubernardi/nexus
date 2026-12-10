-- US-1413: il tutoraggio diventa la presa in carico del beneficiario, in tutti i progetti (PO, 09/12); il diario degli
-- incontri resta solo dove il progetto ha il tutoraggio acceso: all'avvio, oppure quando l'ADMIN lo accende dopo, per
-- le prese in carico aperte (PO, 10/12: le funzionalità aggiunte valgono anche per il pregresso). Spegnendo il
-- tutoraggio le prese in carico aperte tengono il loro diario (US-1401). Fino a V68 ogni tutoraggio era in un progetto
-- con il tutoraggio acceso, quindi aveva il diario. Solo additiva (A16).
ALTER TABLE tutoring
    ADD COLUMN with_diary boolean NOT NULL DEFAULT true;
ALTER TABLE tutoring
    ALTER COLUMN with_diary DROP DEFAULT;
