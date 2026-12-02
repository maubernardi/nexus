## 1. Backend

- [x] 1.1 `GET /beneficiaries/to-anonymize-count` per l'ADMIN (verifica: `BeneficiaryRetentionIT`)

## 2. Frontend

- [x] 2.1 Organismo `HomeShortcuts` con le funzioni per ruolo, numeri e collegamenti piccoli (verifica: test con axe)
- [x] 2.2 Home «Home» con le funzioni in cima e l'elenco delle segnalazioni sotto; voce del menu «Home»

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26), anche a 390 px e con il tema scuro
- [x] 3.2 Collaudo T-52 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
