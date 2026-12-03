## 1. Backend

- [x] 1.1 V67: `started_at` e `closed_at` di `tutoring` come date (verifica: `DomainConstraintsIT`)
- [x] 1.2 `startDate` all'avvio: non futura, non prima della chiusura precedente; nell'audit (verifica: `TutoringIT`)
- [x] 1.3 `closeDate` alla chiusura: non futura, non prima dell'avvio né dell'ultimo incontro; nell'audit (verifica:
      `TutoringCloseIT`)
- [x] 1.4 Conservazione dal momento della registrazione dell'avvio (verifica: `BeneficiaryRetentionIT`)

## 2. Frontend

- [x] 2.1 «Data di avvio» e «Data di chiusura» nelle finestre, proposte a oggi (verifica: test con axe)
- [x] 2.2 Date come giorni nella scheda, in «I miei tutoraggi» e nello storico (verifica: test)

## 3. Prove e verifiche

- [ ] 3.1 Prova in Chrome in locale (A26)
- [ ] 3.2 Collaudo T-58 in `docs/test/collaudo.md`, con i nomi dello schermo (A57)
- [ ] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
