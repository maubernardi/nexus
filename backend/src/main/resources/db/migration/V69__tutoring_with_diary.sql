-- US-1413: il tutoraggio diventa la presa in carico del beneficiario, in tutti i progetti (PO, 09/12); il diario degli
-- incontri resta solo dove il progetto ha il tutoraggio acceso. Si decide all'avvio, come le altre funzionalità
-- (US-1401): spegnendo il tutoraggio le prese in carico già aperte tengono il loro diario. Fino a V68 ogni tutoraggio
-- era in un progetto con il tutoraggio acceso, quindi aveva il diario. Solo additiva (A16).
ALTER TABLE tutoring
    ADD COLUMN with_diary boolean NOT NULL DEFAULT true;
ALTER TABLE tutoring
    ALTER COLUMN with_diary DROP DEFAULT;
