-- Dati DIMOSTRATIVI per lo sviluppo locale (profilo `seed`, nel gruppo `local`): mai in test o produzione.
-- Due aziende inventate «del database attuale» (US-1313): con gli id fissi, l'autore e le voci che lascia
-- l'importazione (US-1309, LegacyIds): l'audit IMPORT, un referente, la nota e una chiamata. I numeri 99001 e 99002 non
-- esistono nel database attuale (il più alto è 14858). Servono a provare nel collaudo che l'azzeramento della
-- pre-produzione le riporta a dopo l'importazione. Il comune lo dà seed/demo-addresses.sql, dopo l'elenco dei comuni.
-- Ripetibile: ON CONFLICT DO NOTHING; i dati del Registro solo sulle aziende ancora come all'importazione, così le
-- modifiche fatte a mano restano al riavvio.

INSERT INTO company (id, name, vat_code, legal_address, business_category_id, activity, phone, email, reliability,
                     project_interest, active, version, created_at, created_by, updated_at, updated_by) VALUES
    (893700000010099001, 'Demo Officina Bianchi', '00000000000', 'Via dei Motori 12', 893700000000000450,
     'Riparazione di auto e moto', '+39 000 3000001', 'officina@demo.invalid', 3, 2, true, 0,
     now(), 'database-attuale', now(), 'database-attuale'),
    (893700000010099002, 'Demo Lavanderia Verdi', '00000000000', 'Via del Bucato 3', 893700000000000423,
     NULL, '+39 000 3000002', NULL, NULL, NULL, true, 0, now(), 'database-attuale', now(), 'database-attuale')
ON CONFLICT DO NOTHING;

-- referenti: LegacyIds.CONTACT + numero * 10 + posizione
INSERT INTO company_contact (id, company_id, position, name, role_id, phone, mobile, email, created_at, created_by)
VALUES (893700000020990010, 893700000010099001, 0, 'Referente Officina', 893700000000000513, NULL, '+39 300 0000091',
        NULL, now(), 'database-attuale'),
       (893700000020990020, 893700000010099002, 0, 'Referente Lavanderia', 893700000000000503, '+39 000 3000012',
        NULL, NULL, now(), 'database-attuale')
ON CONFLICT DO NOTHING;

-- note: LegacyIds.NOTE + numero * 10
INSERT INTO company_note (id, company_id, text, created_at, created_by)
VALUES (893700000030990010, 893700000010099001, 'Nota del database attuale: disponibili per un tirocinio in officina.',
        now(), 'database-attuale'),
       (893700000030990020, 893700000010099002, 'Nota del database attuale: richiamare a settembre.', now(),
        'database-attuale')
ON CONFLICT DO NOTHING;

-- audit dell'importazione: LegacyIds.AUDIT + numero
INSERT INTO audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
VALUES (893700000040099001, 'COMPANY', 893700000010099001, 'IMPORT', '{"legacyNumber": 99001}', now(),
        'database-attuale'),
       (893700000040099002, 'COMPANY', 893700000010099002, 'IMPORT', '{"legacyNumber": 99002}', now(),
        'database-attuale')
ON CONFLICT DO NOTHING;

-- chiamate: LegacyIds.CALL + numero della chiamata
INSERT INTO legacy_call (id, legacy_number, company_id, legacy_company_number, called_at, subject, outcome, outcome_at,
                         notes, handled, internship, stage, ist, work_grant, hiring, giovanisi, project, operator,
                         legacy_updated_at, created_at, created_by)
VALUES (893700000050990001, 990001, 893700000010099001, 99001, '2025-03-10 10:00+01', 'Presentazione del progetto',
        'Interessata', '2025-03-10 10:30+01', 'Chiamata dimostrativa.', true, true, false, false, false, false, false,
        NULL, 'Operatore dimostrativo', NULL, now(), 'database-attuale'),
       (893700000050990002, 990002, 893700000010099002, 99002, '2025-04-02 15:00+02', 'Presentazione del progetto',
        'Da richiamare', NULL, 'Chiamata dimostrativa.', false, false, false, false, false, false, false, NULL,
        'Operatore dimostrativo', NULL, now(), 'database-attuale')
ON CONFLICT DO NOTHING;

-- Registro Imprese (US-516), con società e partite IVA fittizie, come dopo la sua importazione: all'Officina la
-- partita IVA trascritta, alla Lavanderia una proposta da valutare
UPDATE company c
SET vat_code = CASE WHEN demo.outcome = 'APPLIED' THEN demo.registry_vat_code ELSE c.vat_code END,
    registry_vat_code = demo.registry_vat_code,
    registry_name = demo.registry_name,
    registry_town = 'FIRENZE',
    registry_cancelled = false,
    registry_outcome = demo.outcome,
    version = c.version + 1,
    updated_at = now(),
    updated_by = 'registro-imprese'
FROM (VALUES (893700000010099001, '99000000091', 'DEMO OFFICINA BIANCHI S.N.C.', 'APPLIED'),
             (893700000010099002, '99000000098', 'DEMO LAVANDERIA VERDI S.R.L.', 'PROPOSED'))
         AS demo (company_id, registry_vat_code, registry_name, outcome)
WHERE c.id = demo.company_id
  AND c.vat_code = '00000000000'
  AND c.registry_outcome IS NULL
  AND NOT EXISTS (SELECT 1 FROM audit_event a WHERE a.entity_type = 'COMPANY' AND a.entity_id = c.id
                                                AND a.created_by NOT IN ('database-attuale', 'registro-imprese'));

INSERT INTO audit_event (id, entity_type, entity_id, action, changes, created_at, created_by)
VALUES (892398395572130901, 'COMPANY', 893700000010099001, 'REGISTRY_APPLY',
        '{"vatCode": {"before": "00000000000", "after": "99000000091"},
          "registryVatCode": {"before": null, "after": "99000000091"},
          "registryOutcome": {"before": null, "after": "APPLIED"}}', now(), 'registro-imprese'),
       (892398395572130902, 'COMPANY', 893700000010099002, 'REGISTRY_PROPOSE',
        '{"registryVatCode": {"before": null, "after": "99000000098"},
          "registryOutcome": {"before": null, "after": "PROPOSED"}}', now(), 'registro-imprese')
ON CONFLICT DO NOTHING;
