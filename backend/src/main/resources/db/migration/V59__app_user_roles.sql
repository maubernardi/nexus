-- Più ruoli per lo stesso utente (US-117): app_user.role diventa app_user.roles, un array di 1…3 ruoli distinti tra
-- quelli noti, in ordine fisso TUTOR, CALL_CENTER, ADMIN (lo tiene l'applicazione). Array e non tabella a parte:
-- l'utente si legge a ogni richiesta e i ruoli arrivano con la riga. I ruoli di oggi si copiano.

ALTER TABLE app_user ADD COLUMN roles varchar(20)[];

UPDATE app_user SET roles = ARRAY[role]::varchar(20)[];

ALTER TABLE app_user ALTER COLUMN roles SET NOT NULL;

-- solo ruoli noti, almeno uno, senza ripetizioni: gli elementi sono tanti quanti i ruoli noti presenti
ALTER TABLE app_user ADD CONSTRAINT ck_app_user_roles CHECK (
    cardinality(roles) >= 1
    AND roles <@ ARRAY['TUTOR', 'CALL_CENTER', 'ADMIN']::varchar(20)[]
    AND cardinality(roles) = ('TUTOR' = ANY (roles))::int + ('CALL_CENTER' = ANY (roles))::int
                             + ('ADMIN' = ANY (roles))::int
);

ALTER TABLE app_user DROP COLUMN role;
