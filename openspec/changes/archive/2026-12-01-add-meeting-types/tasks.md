## 1. Backend

- [x] 1.1 V62: `meeting_type` con «Pregresso» e `project_meeting_type` (verifica: `DomainConstraintsIT`)
- [x] 1.2 Catalogo `meeting-types`, «Pregresso» non si disattiva (verifica: `CatalogResourceIT`)
- [x] 1.3 Tipologie per progetto per l'ADMIN, con «Pregresso» sempre e l'audit (verifica: `DocumentCatalogIT`)
- [x] 1.4 Dati finti: tipologie A3, B3, B4, Orientamento e Verifica; A3, B3 e B4 per GOL

## 2. Frontend

- [x] 2.1 Sezioni «Tipologie di incontro» e «Tipologie di incontro per progetto» nei cataloghi (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-49 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
