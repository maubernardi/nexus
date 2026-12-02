-- Dati DIMOSTRATIVI per lo sviluppo locale (profilo `seed`, nel gruppo `local`): mai in test o produzione.
-- Script ripetibile e idempotente: ON CONFLICT DO NOTHING (riesecuzioni non duplicano né sovrascrivono).
-- Beneficiari PALESEMENTE FITTIZI (nomi "Beneficiario/a Demo …", vincoli marcati "Dato fittizio") e lingue conosciute.

INSERT INTO beneficiary (id, owner_tutor_id, first_name, last_name, birth_year, gender, nationality, citizenship, residence_zone_id,
                       has_driving_license, license_types, has_vehicle, transport_mode, has_law68, education_level, constraints,
                       created_at, created_by, updated_at, updated_by) VALUES
    -- k1
    (892398395572130071, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiario', 'Demo Uno', 1998, 'M', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'RIFREDI'),
     true, '{B}', true, 'AUTO_PROPRIA', false, 'DIPLOMA', NULL,
     now(), 'seed', now(), 'seed'),
    -- k2
    (892398395572130072, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiaria', 'Demo Due', 2001, 'F', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'SAN_LORENZO'),
     false, '{}', false, 'MEZZI_PUBBLICI', true, 'LICENZA_MEDIA', 'Dato fittizio: necessita di postazione senza barriere architettoniche.',
     now(), 'seed', now(), 'seed'),
    -- k3
    (892398395572130073, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiario', 'Demo Tre', 1990, 'ALTRO', 'MA', 'IT', (SELECT id FROM zone WHERE code = 'CAMPO_DI_MARTE'),
     true, '{AM,B}', false, 'BICICLETTA', false, 'QUALIFICA_PROFESSIONALE', NULL,
     now(), 'seed', now(), 'seed'),
    -- k4
    (892398395572130074, (SELECT id FROM app_user WHERE username = 'tutor2'), 'Beneficiaria', 'Demo Quattro', 1985, 'F', 'RO', 'RO', (SELECT id FROM zone WHERE code = 'GALLUZZO'),
     false, '{}', false, 'A_PIEDI', false, 'DIPLOMA', NULL,
     now(), 'seed', now(), 'seed'),
    -- k5
    (892398395572130075, (SELECT id FROM app_user WHERE username = 'tutor2'), 'Beneficiario', 'Demo Cinque', 2003, 'NON_DICHIARATO', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'ISOLOTTO'),
     true, '{B,C}', true, 'AUTO_PROPRIA', false, 'ITS', 'Dato fittizio: allergia alle polveri.',
     now(), 'seed', now(), 'seed'),
    -- k6 (creato anche da V9 sui database con i dati demo precedenti: stessi valori)
    (892398395576324400, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiaria', 'Demo Sei', 1994, 'F', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'SAN_LORENZO'),
     true, '{B}', false, 'MEZZI_PUBBLICI', false, 'DIPLOMA', NULL,
     now(), 'seed', now(), 'seed'),
    -- k7 (come k6)
    (892398395576324401, (SELECT id FROM app_user WHERE username = 'tutor2'), 'Beneficiario', 'Demo Sette', 1988, 'M', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'ISOLOTTO'),
     false, '{}', false, 'BICICLETTA', false, 'LICENZA_MEDIA', NULL,
     now(), 'seed', now(), 'seed'),
    -- k8: registrata 3 anni fa, con la segnalazione t8 (seed 07): con i 10 anni (US-1314) non è da anonimizzare
    (892398395576324402, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiaria', 'Demo Otto', 1985, 'F', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'RIFREDI'),
     false, '{}', false, 'MEZZI_PUBBLICI', false, 'LAUREA_TRIENNALE', 'Dato fittizio: solo mattina.',
     now() - interval '3 years', 'seed', now() - interval '3 years', 'seed'),
    -- k9: registrata 11 anni fa e mai segnalata, scheda modificata da poco: per provare la conservazione (US-1314), il
    -- controllo notturno la segna «da anonimizzare» perché la modifica della scheda non conta
    (892398395576324403, (SELECT id FROM app_user WHERE username = 'tutor1'), 'Beneficiaria', 'Demo Nove', 1980, 'F', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'ISOLOTTO'),
     false, '{}', false, 'MEZZI_PUBBLICI', false, 'LICENZA_MEDIA', NULL,
     now() - interval '11 years', 'seed', now() - interval '2 days', 'seed'),
    -- k10 e k11: di tutor2 e mai segnalati, per provare il tutoraggio (US-1403): tutor1 li trova solo con il codice
    -- fiscale esatto e ne avvia il tutoraggio
    (892398395576324404, (SELECT id FROM app_user WHERE username = 'tutor2'), 'Beneficiario', 'Demo Dieci', 1992, 'M', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'NOVOLI'),
     false, '{}', false, 'BICICLETTA', false, 'DIPLOMA', NULL,
     now() - interval '1 month', 'seed', now() - interval '1 month', 'seed'),
    (892398395576324405, (SELECT id FROM app_user WHERE username = 'tutor2'), 'Beneficiaria', 'Demo Undici', 1995, 'F', 'IT', 'IT', (SELECT id FROM zone WHERE code = 'CAMPO_DI_MARTE'),
     true, '{B}', false, 'MEZZI_PUBBLICI', false, 'LAUREA_TRIENNALE', NULL,
     now() - interval '2 months', 'seed', now() - interval '2 months', 'seed')
ON CONFLICT DO NOTHING;

-- Codici fiscali FITTIZI ma validi (US-207: struttura e carattere di controllo; comune D612 = Firenze). Demo Cinque e
-- Demo Sei restano senza, per vedere i beneficiari «da completare». Solo dove manca: le riesecuzioni non cambiano nulla.
UPDATE beneficiary SET fiscal_code = v.code
FROM (VALUES (892398395572130071, 'DMNBFC98A01D612F'),
             (892398395572130072, 'DMDBFC01A41D612V'),
             (892398395572130073, 'DMTBFC90A01D612R'),
             (892398395572130074, 'DMQBFC85A41D612Q'),
             (892398395576324401, 'DMSBFC88A01D612V'),
             (892398395576324402, 'DMTBFC85A42D612D'),
             (892398395576324403, 'DMNVBF80A41D612J'),
             (892398395576324404, 'DMDCBF92C15D612V'),
             (892398395576324405, 'DMNDBF95E52D612M')) AS v(id, code)
WHERE beneficiary.id = v.id AND beneficiary.fiscal_code IS NULL;

INSERT INTO beneficiary_language (id, beneficiary_id, language, level, created_at, created_by, updated_at, updated_by) VALUES
    (892398395572130076, 892398395572130071, 'it', 'MADRELINGUA', now(), 'seed', now(), 'seed'),
    (892398395572130077, 892398395572130071, 'en', 'B1', now(), 'seed', now(), 'seed'),
    (892398395572130078, 892398395572130072, 'it', 'MADRELINGUA', now(), 'seed', now(), 'seed'),
    (892398395572130079, 892398395572130073, 'ar', 'MADRELINGUA', now(), 'seed', now(), 'seed'),
    (892398395572130080, 892398395572130073, 'it', 'B2', now(), 'seed', now(), 'seed'),
    (892398395572130081, 892398395572130073, 'fr', 'A2', now(), 'seed', now(), 'seed'),
    (892398395572130082, 892398395572130074, 'ro', 'MADRELINGUA', now(), 'seed', now(), 'seed'),
    (892398395572130083, 892398395572130074, 'it', 'C1', now(), 'seed', now(), 'seed'),
    (892398395572130084, 892398395572130075, 'it', 'MADRELINGUA', now(), 'seed', now(), 'seed'),
    (892398395572130085, 892398395572130075, 'en', 'A2', now(), 'seed', now(), 'seed')
ON CONFLICT DO NOTHING;

-- Database demo creati prima del cambio di terminologia (candidato → beneficiario): nomi fittizi allineati.
UPDATE beneficiary SET first_name = CASE first_name WHEN 'Candidato' THEN 'Beneficiario' ELSE 'Beneficiaria' END,
                       updated_at = now(), updated_by = 'seed'
 WHERE created_by = 'seed' AND first_name IN ('Candidato', 'Candidata');
