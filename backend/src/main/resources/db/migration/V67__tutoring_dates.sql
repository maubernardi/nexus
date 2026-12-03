-- Date di avvio e di chiusura del tutoraggio scelte da chi lo avvia o lo chiude (PO, 03/12): sono dati espliciti, non
-- l'istante del clic. Le colonne diventano date (giorno italiano); i nomi restano. Il momento della registrazione
-- resta in created_at e updated_at. V64 … V66 non sono ancora in produzione.
ALTER TABLE tutoring
    ALTER COLUMN started_at TYPE date USING (started_at AT TIME ZONE 'Europe/Rome')::date,
    ALTER COLUMN closed_at TYPE date USING (closed_at AT TIME ZONE 'Europe/Rome')::date;
