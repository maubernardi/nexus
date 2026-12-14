-- Partita IVA dal Registro Imprese (US-516, PO 11-14/12). L'azienda ricorda la società del Registro abbinata: partita
-- IVA, nome e comune della sede come li scrive il Registro, se è cancellata, e l'esito:
--   PROPOSED = proposta da valutare, APPLIED = partita IVA trascritta, REJECTED = scartata con «Non è lei».
-- Tutti i dati o nessuno. Non contano per l'unicità della partita IVA (uq_company_vat_code): due aziende possono avere
-- la stessa società proposta. Colonne facoltative: la release precedente riparte su questo schema (A16).

ALTER TABLE company
    ADD COLUMN registry_vat_code varchar(11),
    ADD COLUMN registry_name varchar(300),
    ADD COLUMN registry_town varchar(100),
    ADD COLUMN registry_cancelled boolean,
    ADD COLUMN registry_outcome varchar(10);

ALTER TABLE company ADD CONSTRAINT ck_company_registry_complete CHECK (
    (registry_vat_code IS NULL AND registry_name IS NULL AND registry_town IS NULL AND registry_cancelled IS NULL
        AND registry_outcome IS NULL)
    OR (registry_vat_code IS NOT NULL AND btrim(registry_name) <> '' AND btrim(registry_town) <> ''
        AND registry_cancelled IS NOT NULL AND registry_outcome IS NOT NULL));
ALTER TABLE company ADD CONSTRAINT ck_company_registry_vat_code CHECK (registry_vat_code ~ '^[0-9]{11}$');
ALTER TABLE company ADD CONSTRAINT ck_company_registry_outcome
    CHECK (registry_outcome IN ('PROPOSED', 'APPLIED', 'REJECTED'));
