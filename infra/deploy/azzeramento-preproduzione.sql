-- NEXUS — azzeramento della pre-produzione (US-1313, PO 13/12). Via i dati inseriti per prova; restano gli utenti, la
-- configurazione, i cataloghi e le aziende del database attuale, riportate a dopo l'importazione con l'audit (EN-2).
--
-- Con il backend fermo, come proprietario dello schema (nexus_owner), in una sola transazione:
--   psql -X -v ON_ERROR_STOP=1 -v conferma=0 …  prova a vuoto: fa tutto, stampa i conteggi e annulla (ROLLBACK)
--   psql -X -v ON_ERROR_STOP=1 -v conferma=1 …  azzeramento vero (COMMIT)
-- Lo lanciano azzeramento-preproduzione.sh sul server e collaudo.sh azzera sul PC. Se un passo o un controllo non va,
-- non cambia nulla. Le regole di sola aggiunta (audit, storia e note delle aziende, report di chiusura, esclusioni
-- tolte) sono sospese solo dentro la transazione. Stampa solo conteggi, numeri delle aziende e nomi dei cataloghi:
-- nessun dato personale.
\set ON_ERROR_STOP on
\set QUIET on
\pset footer off
\if :{?conferma}
\else
\echo 'Manca -v conferma=0 (prova a vuoto) oppure -v conferma=1 (azzeramento).'
SELECT 1 / 0 AS manca_conferma;
\endif

-- i passi non stampano nulla: alla fine solo il resoconto
\o /dev/null
BEGIN;
SET LOCAL search_path = nexus;

-- Aziende del database attuale: gli id fissi dell'importazione (LegacyIds.COMPANY … LegacyIds.CONTACT - 1). Le altre
-- sono create a mano. Sulle aziende del database attuale una voce dell'audit è «a mano» se non è delle importazioni.
CREATE FUNCTION pg_temp.del_database_attuale(id bigint) RETURNS boolean LANGUAGE sql IMMUTABLE AS
$$ SELECT id BETWEEN 893700000010000000 AND 893700000019999999 $$;
CREATE FUNCTION pg_temp.numero(id bigint) RETURNS bigint LANGUAGE sql IMMUTABLE AS
$$ SELECT id - 893700000010000000 $$;
CREATE FUNCTION pg_temp.automatica(autore text) RETURNS boolean LANGUAGE sql IMMUTABLE AS
$$ SELECT autore IN ('database-attuale', 'registro-imprese') $$;

CREATE TEMP TABLE conteggio (ordine int PRIMARY KEY, voce text NOT NULL, righe bigint NOT NULL) ON COMMIT DROP;
CREATE FUNCTION pg_temp.conta(ordine int, voce text, righe bigint) RETURNS void LANGUAGE sql AS
$$ INSERT INTO pg_temp.conteggio VALUES (ordine, voce, righe) $$;

-- ---------------------------------------------------------------------------------------------------------------
-- 1. Le modifiche a mano delle aziende del database attuale, dall'audit
-- ---------------------------------------------------------------------------------------------------------------
CREATE TEMP TABLE a_mano ON COMMIT DROP AS
SELECT a.id, a.entity_id AS company_id, a.action, a.changes, a.created_at
FROM audit_event a
JOIN company c ON c.id = a.entity_id
WHERE a.entity_type = 'COMPANY' AND pg_temp.del_database_attuale(a.entity_id) AND NOT pg_temp.automatica(a.created_by);

DO $$
DECLARE
    r record;
BEGIN
    -- un'azione a mano che l'azzeramento non sa annullare ferma tutto
    SELECT action, pg_temp.numero(company_id) AS numero INTO r FROM pg_temp.a_mano
    WHERE action NOT IN ('UPDATE', 'ACTIVATE', 'DEACTIVATE', 'REGISTRY_ACCEPT', 'REGISTRY_REJECT', 'NOTE_ADD',
                         'LEGAL_REPRESENTATIVE', 'ATECO_ADD', 'ATECO_REMOVE')
    LIMIT 1;
    IF FOUND THEN
        RAISE EXCEPTION 'azienda n. %: azione a mano % non prevista dall''azzeramento', r.numero, r.action;
    END IF;
END
$$;

-- per ogni azienda e ogni dato, il «prima» della prima modifica a mano: il valore di dopo l'importazione
CREATE TEMP TABLE prima ON COMMIT DROP AS
SELECT DISTINCT ON (m.company_id, f.key) m.company_id, f.key AS dato, f.value -> 'before' AS valore
FROM pg_temp.a_mano m, jsonb_each(m.changes) f
WHERE m.action IN ('UPDATE', 'ACTIVATE', 'DEACTIVATE', 'REGISTRY_ACCEPT', 'REGISTRY_REJECT')
  AND jsonb_typeof(f.value) = 'object' AND f.value ? 'before'
ORDER BY m.company_id, f.key, m.created_at, m.id;

DO $$
DECLARE
    r record;
BEGIN
    SELECT dato, pg_temp.numero(company_id) AS numero INTO r FROM pg_temp.prima
    WHERE dato NOT IN ('name', 'vatCode', 'legalAddress', 'operatingAddress', 'activity', 'reliability',
                       'projectInterest', 'trainingShip', 'active', 'legalMunicipality', 'operatingMunicipality',
                       'businessCategory', 'zone', 'registryOutcome', 'registryVatCode')
    LIMIT 1;
    IF FOUND THEN
        RAISE EXCEPTION 'azienda n. %: il dato % non si sa riportare indietro', r.numero, r.dato;
    END IF;
END
$$;

-- comune dall'etichetta dell'audit, «Nome (PR)»: tra più comuni con lo stesso nome vale quello ancora in vigore
CREATE FUNCTION pg_temp.comune(etichetta text, azienda bigint) RETURNS bigint LANGUAGE plpgsql AS
$$
DECLARE
    trovati bigint[];
    in_vigore bigint[];
BEGIN
    IF etichetta IS NULL THEN
        RETURN NULL;
    END IF;
    SELECT array_agg(m.id), array_agg(m.id) FILTER (WHERE m.valid_to IS NULL) INTO trovati, in_vigore
    FROM nexus.municipality m JOIN nexus.province p ON p.id = m.province_id
    WHERE m.name || ' (' || p.abbreviation || ')' = etichetta;
    IF cardinality(in_vigore) = 1 THEN
        RETURN in_vigore[1];
    ELSIF cardinality(trovati) = 1 THEN
        RETURN trovati[1];
    END IF;
    RAISE EXCEPTION 'azienda n. %: il comune «%» non si trova, o non solo una volta', pg_temp.numero(azienda),
        etichetta;
END
$$;

-- voce di un catalogo dal nome: tra più voci con lo stesso nome vale quella attiva
CREATE FUNCTION pg_temp.voce(catalogo text, nome text, azienda bigint) RETURNS bigint LANGUAGE plpgsql AS
$$
DECLARE
    trovate bigint[];
    attive bigint[];
BEGIN
    IF nome IS NULL THEN
        RETURN NULL;
    END IF;
    EXECUTE format('SELECT array_agg(id), array_agg(id) FILTER (WHERE active) FROM nexus.%I WHERE name = $1',
                   catalogo)
        INTO trovate, attive USING nome;
    IF cardinality(attive) = 1 THEN
        RETURN attive[1];
    ELSIF cardinality(trovate) = 1 THEN
        RETURN trovate[1];
    END IF;
    RAISE EXCEPTION 'azienda n. %: «%» non si trova in %, o non solo una volta', pg_temp.numero(azienda), nome,
        catalogo;
END
$$;

CREATE TEMP TABLE ripristino ON COMMIT DROP AS
SELECT company_id,
       bool_or(dato = 'name') AS ha_name, max(valore #>> '{}') FILTER (WHERE dato = 'name') AS name,
       bool_or(dato = 'vatCode') AS ha_vat_code, max(valore #>> '{}') FILTER (WHERE dato = 'vatCode') AS vat_code,
       bool_or(dato = 'legalAddress') AS ha_legal_address,
       max(valore #>> '{}') FILTER (WHERE dato = 'legalAddress') AS legal_address,
       bool_or(dato = 'operatingAddress') AS ha_operating_address,
       max(valore #>> '{}') FILTER (WHERE dato = 'operatingAddress') AS operating_address,
       bool_or(dato = 'activity') AS ha_activity, max(valore #>> '{}') FILTER (WHERE dato = 'activity') AS activity,
       bool_or(dato = 'reliability') AS ha_reliability,
       max(valore #>> '{}') FILTER (WHERE dato = 'reliability') AS reliability,
       bool_or(dato = 'projectInterest') AS ha_project_interest,
       max(valore #>> '{}') FILTER (WHERE dato = 'projectInterest') AS project_interest,
       bool_or(dato = 'trainingShip') AS ha_training_ship,
       max(valore #>> '{}') FILTER (WHERE dato = 'trainingShip') AS training_ship,
       bool_or(dato = 'active') AS ha_active, max(valore #>> '{}') FILTER (WHERE dato = 'active') AS active,
       bool_or(dato = 'legalMunicipality') AS ha_legal_municipality,
       max(valore #>> '{}') FILTER (WHERE dato = 'legalMunicipality') AS legal_municipality,
       bool_or(dato = 'operatingMunicipality') AS ha_operating_municipality,
       max(valore #>> '{}') FILTER (WHERE dato = 'operatingMunicipality') AS operating_municipality,
       bool_or(dato = 'businessCategory') AS ha_business_category,
       max(valore #>> '{}') FILTER (WHERE dato = 'businessCategory') AS business_category,
       bool_or(dato = 'zone') AS ha_zone, max(valore #>> '{}') FILTER (WHERE dato = 'zone') AS zone,
       bool_or(dato = 'registryOutcome') AS ha_registry_outcome,
       max(valore #>> '{}') FILTER (WHERE dato = 'registryOutcome') AS registry_outcome
FROM pg_temp.prima
-- registryVatCode: «Usa questa partita IVA» registra null come prima, ma la proposta non lascia mai l'azienda
WHERE dato <> 'registryVatCode'
GROUP BY company_id;

SELECT pg_temp.conta(10, 'aziende del database attuale riportate a dopo l''importazione', count(*))
FROM pg_temp.ripristino;
SELECT pg_temp.conta(13, 'aziende con recapiti o referenti cambiati a mano: restano come sono',
                     count(DISTINCT m.company_id))
FROM pg_temp.a_mano m, jsonb_each(m.changes) f
WHERE jsonb_typeof(f.value) = 'object' AND f.value ? 'redacted';

UPDATE company c SET
    name = CASE WHEN r.ha_name THEN r.name ELSE c.name END,
    vat_code = CASE WHEN r.ha_vat_code THEN r.vat_code ELSE c.vat_code END,
    legal_address = CASE WHEN r.ha_legal_address THEN r.legal_address ELSE c.legal_address END,
    operating_address = CASE WHEN r.ha_operating_address THEN r.operating_address ELSE c.operating_address END,
    activity = CASE WHEN r.ha_activity THEN r.activity ELSE c.activity END,
    reliability = CASE WHEN r.ha_reliability THEN r.reliability::int ELSE c.reliability END,
    project_interest = CASE WHEN r.ha_project_interest THEN r.project_interest::int ELSE c.project_interest END,
    training_ship = CASE WHEN r.ha_training_ship THEN r.training_ship::boolean ELSE c.training_ship END,
    active = CASE WHEN r.ha_active THEN r.active::boolean ELSE c.active END,
    legal_municipality_id = CASE WHEN r.ha_legal_municipality
        THEN pg_temp.comune(r.legal_municipality, c.id) ELSE c.legal_municipality_id END,
    operating_municipality_id = CASE WHEN r.ha_operating_municipality
        THEN pg_temp.comune(r.operating_municipality, c.id) ELSE c.operating_municipality_id END,
    business_category_id = CASE WHEN r.ha_business_category
        THEN pg_temp.voce('business_category', r.business_category, c.id) ELSE c.business_category_id END,
    zone_id = CASE WHEN r.ha_zone THEN pg_temp.voce('zone', r.zone, c.id) ELSE c.zone_id END,
    registry_outcome = CASE WHEN r.ha_registry_outcome THEN r.registry_outcome ELSE c.registry_outcome END,
    -- un modulo aperto prima dell'azzeramento riceve il 409
    version = c.version + 1,
    updated_at = now(),
    updated_by = 'azzeramento'
FROM pg_temp.ripristino r
WHERE c.id = r.company_id;

SELECT pg_temp.conta(11, '  di cui di nuovo da completare, senza proposta del Registro Imprese',
                     count(*) FILTER (WHERE c.vat_code = '00000000000' AND c.registry_outcome IS NULL)),
       pg_temp.conta(12, '  di cui con la proposta del Registro Imprese di nuovo da valutare',
                     count(*) FILTER (WHERE c.registry_outcome = 'PROPOSED'
                                        AND (r.ha_registry_outcome OR r.ha_vat_code)))
FROM pg_temp.ripristino r JOIN company c ON c.id = r.company_id;

-- ---------------------------------------------------------------------------------------------------------------
-- 2. Via i dati di prova
-- ---------------------------------------------------------------------------------------------------------------
SELECT pg_temp.conta(20, 'segnalazioni', count(*)) FROM ticket;
SELECT pg_temp.conta(21, 'beneficiari', count(*)) FROM beneficiary;
SELECT pg_temp.conta(22, 'prese in carico', count(*)) FROM tutoring;
SELECT pg_temp.conta(23, 'incontri del diario', count(*)) FROM tutoring_meeting;
SELECT pg_temp.conta(24, 'tirocini', count(*)) FROM internship;
SELECT pg_temp.conta(25, 'report di chiusura', count(*)) FROM closure_report;
SELECT pg_temp.conta(26, 'mansioni', count(*)) FROM job_slot;
SELECT pg_temp.conta(27, 'annunci della bacheca', count(*)) FROM board_post;
SELECT pg_temp.conta(28, 'richieste di contatto', count(*)) FROM contact_request;
SELECT pg_temp.conta(29, 'avvisi', count(*)) FROM notification;
SELECT pg_temp.conta(30, 'aziende create a mano', count(*)) FROM company WHERE NOT pg_temp.del_database_attuale(id);
SELECT pg_temp.conta(31, 'note aggiunte a mano', count(*)) FROM company_note WHERE created_by <> 'database-attuale';
SELECT pg_temp.conta(32, 'legali rappresentanti', count(*)) FROM company_legal_representative;
SELECT pg_temp.conta(33, 'codici ATECO', count(*)) FROM company_ateco_code;
SELECT pg_temp.conta(34, 'curriculum caricati',
                     count(*)) FROM stored_file f WHERE NOT EXISTS (SELECT 1 FROM document_template t
                                                                     WHERE t.file_id = f.id);

-- regole di sola aggiunta sospese fino alla fine della transazione (i trigger dei vincoli restano)
ALTER TABLE audit_event DISABLE TRIGGER USER;
ALTER TABLE company_audit_event DISABLE TRIGGER USER;
ALTER TABLE company_note DISABLE TRIGGER USER;
ALTER TABLE closure_report DISABLE TRIGGER USER;
ALTER TABLE removed_company_exclusion DISABLE TRIGGER USER;

-- TRUNCATE senza CASCADE: se una tabella che punta a queste mancasse dall'elenco, PostgreSQL si fermerebbe invece di
-- svuotarla di nascosto. Legali rappresentanti e ATECO li mette solo la scheda: l'importazione no.
TRUNCATE contact_request_attempt, contact_request, closure_report, internship_training_project, internship_extension,
    internship_schedule_day, internship_suspension, internship_company_tutor, internship, notification,
    ticket_status_history, ticket_company_blacklist, removed_company_exclusion, company_audit_event, board_post, ticket,
    job_slot, company_legal_representative, company_ateco_code, tutoring_meeting, tutoring, beneficiary_language,
    beneficiary;

DELETE FROM company_note WHERE created_by <> 'database-attuale' OR NOT pg_temp.del_database_attuale(company_id);
DELETE FROM company_contact WHERE NOT pg_temp.del_database_attuale(company_id);
DELETE FROM company WHERE NOT pg_temp.del_database_attuale(id);

-- curriculum dei beneficiari: i file che nessun modello dei documenti usa (il contenuto se ne va in cascata)
DELETE FROM stored_file f WHERE NOT EXISTS (SELECT 1 FROM document_template t WHERE t.file_id = f.id);

-- audit: via la storia di quello che si è tolto e delle modifiche a mano annullate; restano utenti, configurazione e
-- importazioni
WITH tolte AS (
    DELETE FROM audit_event
    WHERE entity_type IN ('TICKET', 'BENEFICIARY', 'JOB_SLOT', 'BOARD_POST', 'CONTACT_REQUEST')
       OR (entity_type = 'COMPANY'
           AND (NOT pg_temp.del_database_attuale(entity_id) OR NOT pg_temp.automatica(created_by)))
    RETURNING 1
)
SELECT pg_temp.conta(35, 'voci dell''audit di quello che si è tolto o annullato', count(*)) FROM tolte;

ALTER TABLE audit_event ENABLE TRIGGER USER;
ALTER TABLE company_audit_event ENABLE TRIGGER USER;
ALTER TABLE company_note ENABLE TRIGGER USER;
ALTER TABLE closure_report ENABLE TRIGGER USER;
ALTER TABLE removed_company_exclusion ENABLE TRIGGER USER;

-- ---------------------------------------------------------------------------------------------------------------
-- 3. Contatori: tutte le sequenze dello schema ripartono da 1
-- ---------------------------------------------------------------------------------------------------------------
DO $$
DECLARE
    s record;
BEGIN
    FOR s IN SELECT sequencename FROM pg_sequences WHERE schemaname = 'nexus' LOOP
        EXECUTE format('ALTER SEQUENCE nexus.%I RESTART WITH 1', s.sequencename);
    END LOOP;
END
$$;
SELECT pg_temp.conta(40, 'contatori ripartiti da 1', count(*)) FROM pg_sequences WHERE schemaname = 'nexus';

-- ---------------------------------------------------------------------------------------------------------------
-- 4. Controlli: se uno non torna, la transazione si annulla e il database resta com'era
-- ---------------------------------------------------------------------------------------------------------------
DO $$
DECLARE
    t text;
    n bigint;
BEGIN
    FOREACH t IN ARRAY ARRAY['ticket', 'ticket_status_history', 'ticket_company_blacklist', 'board_post',
            'internship', 'closure_report', 'notification', 'beneficiary', 'beneficiary_language', 'tutoring',
            'tutoring_meeting', 'job_slot', 'contact_request', 'contact_request_attempt', 'company_audit_event',
            'removed_company_exclusion', 'company_legal_representative', 'company_ateco_code'] LOOP
        EXECUTE format('SELECT count(*) FROM nexus.%I', t) INTO n;
        IF n <> 0 THEN
            RAISE EXCEPTION 'azzeramento incompleto: % righe in %', n, t;
        END IF;
    END LOOP;
    IF EXISTS (SELECT 1 FROM nexus.company WHERE NOT pg_temp.del_database_attuale(id)) THEN
        RAISE EXCEPTION 'azzeramento incompleto: restano aziende create a mano';
    END IF;
    IF EXISTS (SELECT 1 FROM nexus.company_note WHERE created_by <> 'database-attuale') THEN
        RAISE EXCEPTION 'azzeramento incompleto: restano note aggiunte a mano';
    END IF;
    IF EXISTS (SELECT 1 FROM nexus.audit_event
               WHERE entity_type IN ('TICKET', 'BENEFICIARY', 'JOB_SLOT', 'BOARD_POST', 'CONTACT_REQUEST')
                  OR (entity_type = 'COMPANY' AND NOT pg_temp.automatica(created_by))) THEN
        RAISE EXCEPTION 'azzeramento incompleto: audit di dati tolti o di modifiche a mano';
    END IF;
    -- una partita IVA del Registro resta solo se l'ha trascritta l'importazione del Registro
    IF EXISTS (SELECT 1 FROM nexus.company c
               WHERE c.registry_outcome = 'APPLIED'
                 AND NOT EXISTS (SELECT 1 FROM nexus.audit_event a
                                 WHERE a.entity_type = 'COMPANY' AND a.entity_id = c.id
                                   AND a.action = 'REGISTRY_APPLY')) THEN
        RAISE EXCEPTION 'azzeramento incompleto: partite IVA del Registro usate a mano';
    END IF;
    IF EXISTS (SELECT 1 FROM pg_sequences
               WHERE schemaname = 'nexus' AND (last_value IS NOT NULL OR start_value <> 1)) THEN
        RAISE EXCEPTION 'azzeramento incompleto: un contatore non riparte da 1';
    END IF;
    IF EXISTS (SELECT 1 FROM pg_trigger tg
               JOIN pg_class c ON c.oid = tg.tgrelid
               JOIN pg_namespace ns ON ns.oid = c.relnamespace
               WHERE ns.nspname = 'nexus' AND NOT tg.tgisinternal AND tg.tgenabled = 'D') THEN
        RAISE EXCEPTION 'regole di sola aggiunta ancora sospese';
    END IF;
END
$$;

-- ---------------------------------------------------------------------------------------------------------------
-- 5. Resoconto
-- ---------------------------------------------------------------------------------------------------------------
SELECT pg_temp.conta(50, 'utenti', count(*)) FROM app_user;
SELECT pg_temp.conta(51, 'aziende del database attuale', count(*)) FROM company;
SELECT pg_temp.conta(52, '  con la partita IVA', count(*)) FROM company WHERE vat_code <> '00000000000';
SELECT pg_temp.conta(53, '  da valutare', count(*)) FROM company WHERE registry_outcome = 'PROPOSED';
SELECT pg_temp.conta(54, 'referenti', count(*)) FROM company_contact;
SELECT pg_temp.conta(55, 'note del database attuale', count(*)) FROM company_note;
SELECT pg_temp.conta(56, 'chiamate del database attuale', count(*)) FROM legacy_call;

\o
\echo
\echo 'Tornano come dopo l''importazione (10-13), si tolgono (20-35), contatori (40), restano (50-56):'
SELECT ordine AS n, voce, righe FROM pg_temp.conteggio ORDER BY ordine;

\if :conferma
COMMIT;
\echo 'Azzeramento fatto.'
\else
ROLLBACK;
\echo 'Prova a vuoto: transazione annullata, il database non è cambiato.'
\endif
