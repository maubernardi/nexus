-- Dati DIMOSTRATIVI per lo sviluppo locale (profilo `seed`, nel gruppo `local`): mai in test o produzione.
-- Script ripetibile e idempotente: ON CONFLICT DO NOTHING (riesecuzioni non duplicano né sovrascrivono).
-- Utenti: external_id = id del realm Keycloak di sviluppo e degli utenti mock. Il primo ADMIN nasce qui (bootstrap).
-- Assegnazioni: tutor1 -> GOL; tutor2 -> GOL + POLIS (visibilità incrociata provabile); tutor.operatore (Tutor e
-- Operatore, US-117) -> GOL. CC e ADMIN hanno visibilità globale. supervisore (US-1410): Supervisore di POLIS, a parte
-- dai progetti del Tutor.

INSERT INTO app_user (id, external_id, username, first_name, last_name, email, phone, roles, active, created_at, created_by, updated_at, updated_by) VALUES
    (892398395572130057, '00000000-0000-4000-8000-000000000001', 'tutor1', 'Tutor', 'Uno', 'tutor1@nexus.local', '+39 000 0000001', ARRAY['TUTOR']::varchar(20)[], true, now(), 'seed', now(), 'seed'),
    (892398395572130058, '00000000-0000-4000-8000-000000000002', 'tutor2', 'Tutor', 'Due', 'tutor2@nexus.local', '+39 000 0000002', ARRAY['TUTOR']::varchar(20)[], true, now(), 'seed', now(), 'seed'),
    (892398395572130059, '00000000-0000-4000-8000-000000000003', 'operatore.cc', 'Operatore', 'Call Center', 'operatore.cc@nexus.local', '+39 000 0000003', ARRAY['CALL_CENTER']::varchar(20)[], true, now(), 'seed', now(), 'seed'),
    (892398395572130060, '00000000-0000-4000-8000-000000000004', 'admin', 'Amministratore', 'Nexus', 'admin@nexus.local', NULL, ARRAY['ADMIN']::varchar(20)[], true, now(), 'seed', now(), 'seed'),
    -- Tutor e Operatore insieme (US-117)
    (892398395576324611, '00000000-0000-4000-8000-000000000005', 'tutor.operatore', 'Tutor', 'Operatore', 'tutor.operatore@nexus.local', NULL, ARRAY['TUTOR', 'CALL_CENTER']::varchar(20)[], true, now(), 'seed', now(), 'seed'),
    -- solo i report dei suoi progetti (US-1410)
    (892398395576324612, '00000000-0000-4000-8000-000000000006', 'supervisore', 'Supervisore', 'Progetti', 'supervisore@nexus.local', NULL, ARRAY['SUPERVISOR']::varchar(20)[], true, now(), 'seed', now(), 'seed')
ON CONFLICT DO NOTHING;

INSERT INTO user_project (user_id, project_id, created_at, created_by) VALUES
    ((SELECT id FROM app_user WHERE username = 'tutor1'), (SELECT id FROM project WHERE code = 'GOL'), now(), 'seed'),
    ((SELECT id FROM app_user WHERE username = 'tutor2'), (SELECT id FROM project WHERE code = 'GOL'), now(), 'seed'),
    ((SELECT id FROM app_user WHERE username = 'tutor2'), (SELECT id FROM project WHERE code = 'POLIS'), now(), 'seed'),
    ((SELECT id FROM app_user WHERE username = 'tutor.operatore'), (SELECT id FROM project WHERE code = 'GOL'), now(), 'seed')
ON CONFLICT DO NOTHING;

INSERT INTO supervisor_project (user_id, project_id, created_at, created_by) VALUES
    ((SELECT id FROM app_user WHERE username = 'supervisore'), (SELECT id FROM project WHERE code = 'POLIS'), now(), 'seed')
ON CONFLICT DO NOTHING;
