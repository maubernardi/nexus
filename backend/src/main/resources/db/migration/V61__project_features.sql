-- US-1401: tutoraggio e segnalazioni come funzionalità del progetto. I progetti di oggi fanno solo segnalazioni
-- (PO, 30/11): segnalazioni accese, tutoraggio spento.
ALTER TABLE project ADD COLUMN referrals_enabled boolean NOT NULL DEFAULT true;
ALTER TABLE project ADD COLUMN tutoring_enabled boolean NOT NULL DEFAULT false;
