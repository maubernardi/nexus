## 1. Backend

- [x] 1.1 V63: `actor_roles` in `audit_event`, `company_audit_event`, `ticket_company_blacklist`,
      `removed_company_exclusion` (con `excluded_by_roles`) (verifica: `DomainConstraintsIT`)
- [x] 1.2 Ruoli dall'endpoint della richiesta e dall'utente, scritti al salvataggio (verifica: IT)
- [x] 1.3 `authorRoles` nella cronologia della segnalazione e nello storico dell'azienda (verifica: IT)

## 2. Frontend

- [x] 2.1 Ruolo accanto al nome nella cronologia e nello storico (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-51 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
