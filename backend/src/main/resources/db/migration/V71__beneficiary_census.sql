-- Censimento del beneficiario (US-208, PO 09-11/12).
-- 1. Tutti i dati della persona nella scheda del beneficiario: data e luogo di nascita e residenza (versione del comune,
--    via, numero civico), finora nella scheda del tirocinio (US-1007), con i nomi delle colonne di internship.
-- 2. Al censimento sono obbligatori solo nome, cognome, codice fiscale, sesso e anno di nascita (Q23): zona, patente,
--    mezzo proprio e L. 68/99 possono mancare (PO, 11/12), e la patente può essere «non indicata».
-- 3. I dati già scritti nelle schede dei tirocini passano nella scheda del beneficiario: per ogni dato quello della scheda
--    più recente che lo ha, solo dove il beneficiario non lo ha; la residenza intera. Il codice fiscale solo se nessun
--    altro beneficiario lo ha. Poi si cancellano dalle schede dei tirocini.
-- Le colonne di internship restano, vuote: la release precedente riparte su questo schema (A16); si tolgono dopo il
-- passaggio in produzione. È pre-produzione: queste righe non hanno audit, come V70.

ALTER TABLE beneficiary ADD COLUMN birth_date date;
ALTER TABLE beneficiary ADD COLUMN birth_place varchar(200);
ALTER TABLE beneficiary ADD COLUMN residence_municipality_id bigint;
ALTER TABLE beneficiary ADD COLUMN residence_street varchar(300);
ALTER TABLE beneficiary ADD COLUMN residence_street_number varchar(20);

ALTER TABLE beneficiary ADD CONSTRAINT fk_beneficiary_residence_municipality FOREIGN KEY (residence_municipality_id)
    REFERENCES municipality (id);
CREATE INDEX ix_beneficiary_residence_municipality ON beneficiary (residence_municipality_id);

ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_birth_place
    CHECK (birth_place IS NULL OR btrim(birth_place) <> '');
ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_residence_street
    CHECK (residence_street IS NULL OR btrim(residence_street) <> '');
ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_residence_street_number
    CHECK (residence_street_number IS NULL OR btrim(residence_street_number) <> '');

-- dati del Call Center facoltativi: null = non indicato
ALTER TABLE beneficiary ALTER COLUMN residence_zone_id DROP NOT NULL;
ALTER TABLE beneficiary ALTER COLUMN has_driving_license DROP NOT NULL;
ALTER TABLE beneficiary ALTER COLUMN has_driving_license DROP DEFAULT;
ALTER TABLE beneficiary ALTER COLUMN has_vehicle DROP NOT NULL;
ALTER TABLE beneficiary ALTER COLUMN has_vehicle DROP DEFAULT;
ALTER TABLE beneficiary ALTER COLUMN has_law68 DROP NOT NULL;
ALTER TABLE beneficiary ALTER COLUMN has_law68 DROP DEFAULT;

-- patente: con la patente almeno un tipo; senza patente o non indicata nessun tipo (un CHECK con null passerebbe)
ALTER TABLE beneficiary DROP CONSTRAINT ck_beneficiary_driving_license;
ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_driving_license CHECK (
    (has_driving_license IS NOT NULL OR cardinality(license_types) = 0)
    AND (has_driving_license IS NULL OR has_driving_license = (cardinality(license_types) > 0))
);

-- dati delle schede dei tirocini: ogni dato dalla scheda più recente (per data della segnalazione) che lo ha
UPDATE beneficiary b
SET birth_date = s.birth_date
FROM (SELECT DISTINCT ON (t.beneficiary_id) t.beneficiary_id, i.birth_date
      FROM internship i
               JOIN ticket t ON t.id = i.ticket_id
      -- l'anno di nascita del beneficiario non va prima del 1900 (ck_beneficiary_birth_year)
      WHERE i.birth_date IS NOT NULL AND i.birth_date >= DATE '1900-01-01'
      ORDER BY t.beneficiary_id, t.created_at DESC, i.id DESC) s
WHERE b.id = s.beneficiary_id
  AND b.birth_date IS NULL
  AND b.anonymized_at IS NULL;

UPDATE beneficiary b
SET birth_place = s.birth_place
FROM (SELECT DISTINCT ON (t.beneficiary_id) t.beneficiary_id, btrim(i.birth_place) AS birth_place
      FROM internship i
               JOIN ticket t ON t.id = i.ticket_id
      WHERE btrim(i.birth_place) <> ''
      ORDER BY t.beneficiary_id, t.created_at DESC, i.id DESC) s
WHERE b.id = s.beneficiary_id
  AND b.birth_place IS NULL
  AND b.anonymized_at IS NULL;

-- la residenza è una voce sola: tutte le sue parti dalla scheda più recente che ne ha almeno una
UPDATE beneficiary b
SET residence_municipality_id = s.residence_municipality_id,
    residence_street = s.residence_street,
    residence_street_number = s.residence_street_number
FROM (SELECT DISTINCT ON (t.beneficiary_id) t.beneficiary_id, i.residence_municipality_id,
                                            NULLIF(btrim(i.residence), '') AS residence_street,
                                            NULLIF(btrim(i.residence_street_number), '') AS residence_street_number
      FROM internship i
               JOIN ticket t ON t.id = i.ticket_id
      WHERE i.residence_municipality_id IS NOT NULL
         OR btrim(i.residence) <> ''
         OR btrim(i.residence_street_number) <> ''
      ORDER BY t.beneficiary_id, t.created_at DESC, i.id DESC) s
WHERE b.id = s.beneficiary_id
  AND b.residence_municipality_id IS NULL
  AND b.residence_street IS NULL
  AND b.residence_street_number IS NULL
  AND b.anonymized_at IS NULL;

-- codice fiscale: solo a chi non lo ha, se nessun altro beneficiario lo ha e se porta a un solo beneficiario
WITH candidate AS (
    SELECT DISTINCT ON (t.beneficiary_id) t.beneficiary_id, i.fiscal_code
    FROM internship i
             JOIN ticket t ON t.id = i.ticket_id
    WHERE i.fiscal_code IS NOT NULL
    ORDER BY t.beneficiary_id, t.created_at DESC, i.id DESC
), free AS (
    SELECT c.beneficiary_id, c.fiscal_code
    FROM candidate c
             JOIN beneficiary b ON b.id = c.beneficiary_id
    WHERE b.fiscal_code IS NULL
      AND b.anonymized_at IS NULL
      AND NOT EXISTS (SELECT 1 FROM beneficiary o WHERE o.fiscal_code = c.fiscal_code)
)
UPDATE beneficiary b
SET fiscal_code = f.fiscal_code
FROM free f
WHERE b.id = f.beneficiary_id
  AND (SELECT count(*) FROM free g WHERE g.fiscal_code = f.fiscal_code) = 1;

-- con la data di nascita, l'anno è quello della data
UPDATE beneficiary
SET birth_year = extract(YEAR FROM birth_date)::smallint
WHERE birth_date IS NOT NULL
  AND birth_year <> extract(YEAR FROM birth_date);

ALTER TABLE beneficiary ADD CONSTRAINT ck_beneficiary_birth_year_date
    CHECK (birth_date IS NULL OR birth_year = extract(YEAR FROM birth_date));

-- i dati della persona stanno ora solo nella scheda del beneficiario
UPDATE internship
SET fiscal_code = NULL,
    birth_date = NULL,
    birth_place = NULL,
    residence_municipality_id = NULL,
    residence = NULL,
    residence_street_number = NULL
WHERE fiscal_code IS NOT NULL
   OR birth_date IS NOT NULL
   OR birth_place IS NOT NULL
   OR residence_municipality_id IS NOT NULL
   OR residence IS NOT NULL
   OR residence_street_number IS NOT NULL;
