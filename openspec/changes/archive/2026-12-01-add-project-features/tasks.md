## 1. Backend

- [x] 1.1 V61: `project.referrals_enabled` e `project.tutoring_enabled` (verifica: `DomainConstraintsIT`)
- [x] 1.2 Funzionalità dei progetti per l'ADMIN, con l'audit (verifica: `DocumentCatalogResourceIT`)
- [x] 1.3 Segnalazione, candidatura e correzione solo nei progetti con le segnalazioni accese; `/me/projects` con le
      funzionalità (verifica: IT delle segnalazioni)

## 2. Frontend

- [x] 2.1 Sezione «Funzionalità dei progetti» nei cataloghi (verifica: test con axe)
- [x] 2.2 Modulo, candidatura e correzione con i soli progetti con le segnalazioni accese (verifica: test)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-48 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
