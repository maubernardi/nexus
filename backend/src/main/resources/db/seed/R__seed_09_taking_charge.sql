-- Dati DIMOSTRATIVI per lo sviluppo locale (profilo `seed`, nel gruppo `local`): mai in test o produzione.
-- Script ripetibile e idempotente: tocca solo le segnalazioni aperte ancora senza presa in carico.
-- US-1414: la segnalazione nasce dalla presa in carico del beneficiario. Gli script del seed girano dopo le migrazioni,
-- quindi V70 non vede le segnalazioni demo: qui si applica la stessa regola (presa in carico con il Tutor, il progetto
-- e il giorno della segnalazione; il diario se il progetto ha il tutoraggio acceso; id = id della segnalazione).
UPDATE ticket t
SET tutoring_id = tu.id
FROM tutoring tu
WHERE t.tutoring_id IS NULL
  AND t.status <> 'FORM_RESTITUZIONE'
  AND tu.beneficiary_id = t.beneficiary_id
  AND tu.project_id = t.project_id
  AND tu.tutor_id = t.tutor_id
  AND tu.closed_at IS NULL;

INSERT INTO tutoring (id, beneficiary_id, project_id, tutor_id, with_diary, started_at, created_at, created_by,
                      updated_at, updated_by)
SELECT t.id, t.beneficiary_id, t.project_id, t.tutor_id, p.tutoring_enabled,
       (t.created_at AT TIME ZONE 'Europe/Rome')::date, now(), 'seed', now(), 'seed'
FROM ticket t
         JOIN project p ON p.id = t.project_id
         JOIN beneficiary b ON b.id = t.beneficiary_id
WHERE t.tutoring_id IS NULL
  AND t.status <> 'FORM_RESTITUZIONE'
  AND b.anonymized_at IS NULL
  AND NOT EXISTS (SELECT 1 FROM tutoring o WHERE o.beneficiary_id = t.beneficiary_id AND o.closed_at IS NULL)
ON CONFLICT DO NOTHING;

UPDATE ticket t
SET tutoring_id = t.id
WHERE t.tutoring_id IS NULL
  AND t.status <> 'FORM_RESTITUZIONE'
  AND EXISTS (SELECT 1 FROM tutoring tu WHERE tu.id = t.id);
