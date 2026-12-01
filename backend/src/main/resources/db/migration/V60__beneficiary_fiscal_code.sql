-- Codice fiscale del beneficiario (US-207): obbligatorio per i nuovi (lo controlla l'applicazione, anche il carattere di
-- controllo), unico, in maiuscolo. I beneficiari di oggi non l'hanno: restano «da completare» finché il Tutor lo inserisce.
-- L'anonimizzazione lo cancella (US-1303).

ALTER TABLE beneficiary ADD COLUMN fiscal_code varchar(16);

ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_fiscal_code
    CHECK (fiscal_code IS NULL OR fiscal_code ~ '^[A-Z0-9]{16}$');

ALTER TABLE beneficiary ADD CONSTRAINT uq_beneficiary_fiscal_code UNIQUE (fiscal_code);
