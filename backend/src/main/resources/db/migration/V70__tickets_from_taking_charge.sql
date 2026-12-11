-- US-1414: la segnalazione nasce dalla presa in carico del beneficiario, nel suo progetto, e vi resta collegata (PO,
-- 09/12). Le segnalazioni aperte di oggi senza presa in carico:
-- 1. se il loro Tutor ha già in carico il beneficiario nello stesso progetto, si collegano a quella presa in carico;
-- 2. se nessuno ha in carico il beneficiario, ricevono una presa in carico nuova, con il Tutor, il progetto e il giorno
--    della segnalazione, e con il diario se il progetto ha il tutoraggio acceso (US-1413);
-- 3. negli altri casi (in carico a un altro Tutor o in un altro progetto) restano come sono.
-- Come id della presa in carico si riusa quello della segnalazione, un TSID già univoco (come V18). È pre-produzione:
-- queste righe non hanno audit e i dati di prova si azzerano con US-1313. Solo dati, nessuno schema cambia (A16).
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
       (t.created_at AT TIME ZONE 'Europe/Rome')::date, now(), 'V70', now(), 'V70'
FROM ticket t
         JOIN project p ON p.id = t.project_id
         JOIN beneficiary b ON b.id = t.beneficiary_id
WHERE t.tutoring_id IS NULL
  AND t.status <> 'FORM_RESTITUZIONE'
  AND b.anonymized_at IS NULL
  AND NOT EXISTS (SELECT 1 FROM tutoring o WHERE o.beneficiary_id = t.beneficiary_id AND o.closed_at IS NULL);

UPDATE ticket t
SET tutoring_id = t.id
WHERE t.tutoring_id IS NULL
  AND t.status <> 'FORM_RESTITUZIONE'
  AND EXISTS (SELECT 1 FROM tutoring tu WHERE tu.id = t.id);
