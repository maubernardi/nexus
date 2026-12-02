## 1. Backend

- [x] 1.1 V64: tabella `tutoring` con `uq_tutoring_open_beneficiary`, `ck_tutoring_dates` e le chiavi esterne
      (verifica: `DomainConstraintsIT`)
- [x] 1.2 Avvio del tutoraggio con i controlli di progetto, codice fiscale, anonimizzazione, tutoraggio e segnalazione
      aperti; audit `TUTORING_STARTED` (verifica: IT)
- [x] 1.3 Ricerca per codice fiscale esatto (verifica: IT)
- [x] 1.4 Scheda ed elenco: tutoraggio in corso, blocco, visibilità e modifica secondo Q14 (verifica: IT)
- [x] 1.5 L'avvio conta come attività per la conservazione (verifica: `BeneficiaryRetentionIT`)
- [x] 1.6 Dati finti: due beneficiari di `tutor2` senza segnalazioni

## 2. Frontend

- [x] 2.1 Sezione «Tutoraggio» nella scheda del beneficiario, con avvio e scelta del progetto (verifica: test con axe)
- [x] 2.2 «Trova con il codice fiscale» in «I miei beneficiari» (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-53 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
