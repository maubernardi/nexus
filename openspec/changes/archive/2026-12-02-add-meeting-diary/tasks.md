## 1. Backend

- [x] 1.1 V65: tabella `tutoring_meeting` con `ck_tutoring_meeting_notes` e le chiavi esterne (verifica:
      `DomainConstraintsIT`)
- [x] 1.2 Diario: lettura con le note al Tutor e al Coordinatore, aggiunta e correzione del Tutor del tutoraggio aperto,
      audit senza note (verifica: `TutoringDiaryIT`)
- [x] 1.3 Ultimo incontro e numero in «I miei tutoraggi»; l'id del tutoraggio nella scheda a chi vede il diario
      (verifica: `TutoringDiaryIT`)
- [x] 1.4 Conservazione: l'incontro conta come attività; l'anonimizzazione cancella le note (verifica:
      `BeneficiaryRetentionIT`)
- [x] 1.5 `tutoring_meeting` nella pulizia della demo (verifica: `DemoCleanupIT`)

## 2. Frontend

- [x] 2.1 Diario nella sezione «Tutoraggio» con la finestra per registrare e correggere (verifica: test con axe)
- [x] 2.2 «Ultimo incontro» e «Incontri» in «I miei tutoraggi» (verifica: test)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-55 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
