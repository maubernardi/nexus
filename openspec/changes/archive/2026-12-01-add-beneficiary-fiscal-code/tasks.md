## 1. Backend

- [x] 1.1 V60: `beneficiary.fiscal_code` con i vincoli per nome (verifica: `DomainConstraintsIT`)
- [x] 1.2 Codice obbligatorio, controllato, maiuscolo e unico in registrazione e modifica; audit «cambiato»;
      anonimizzazione (verifica: `BeneficiaryResourceIT`, `BeneficiaryRetentionIT`)
- [x] 1.3 «Da completare» nell'elenco; codice proposto nella scheda del tirocinio (verifica: test)

## 2. Frontend

- [x] 2.1 Campo nel modulo, «da completare» nell'elenco e nella scheda (verifica: test con axe)

## 3. Prove e verifiche

- [x] 3.1 Prova in Chrome in locale (A26)
- [x] 3.2 Collaudo T-47 in `docs/test/collaudo.md`
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
