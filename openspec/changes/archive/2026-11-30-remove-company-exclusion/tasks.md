## 1. Backend

- [x] 1.1 V58: tabella `removed_company_exclusion` in sola aggiunta, con i vincoli testati per nome (verifica:
      `DomainConstraintsIT`); `pulizia-demo.sql` la svuota (verifica: `DemoCleanupIT`)
- [x] 1.2 `POST /tickets/{id}/exclusions/{companyId}/removal`: Call Center e ADMIN, motivo obbligatorio, segnalazione
      presa in carico in lavorazione o riaperta, `409` se già tolta (verifica: `TicketMatchingIT`)
- [x] 1.3 Esclusioni tolte nell'elenco, voce `COMPANY_EXCLUSION_REMOVE` nella cronologia, `ESCLUSIONE_TOLTA` nello
      storico dell'azienda (verifica: test)

## 2. Frontend

- [x] 2.1 «Togli l'esclusione» con il motivo, esito annunciato, esclusioni tolte a parte, voci nella cronologia e nello
      storico dell'azienda (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-44 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
