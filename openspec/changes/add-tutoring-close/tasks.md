## 1. Backend

- [x] 1.1 V66: `outcome` di `tutoring` con `ck_tutoring_outcome` e `ck_tutoring_closed_outcome` (verifica:
      `DomainConstraintsIT`)
- [x] 1.2 Chiusura con l'esito del Tutor o del Coordinatore, audit; `closable` nella scheda (verifica: `TutoringCloseIT`)

## 2. Frontend

- [x] 2.1 «Chiudi il tutoraggio» con la finestra dell'esito nella sezione «Tutoraggio» (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-56 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
