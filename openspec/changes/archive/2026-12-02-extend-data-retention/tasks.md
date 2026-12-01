## 1. Backend

- [x] 1.1 Periodo predefinito `P10Y` (`application.yml`, `ApplicationProperties`)
- [x] 1.2 Ultima attività dalle segnalazioni e dalle schede dei tirocini, o dalla registrazione; la modifica della scheda
      non conta e non toglie il segno (verifica: `BeneficiaryRetentionIT`)
- [x] 1.3 Il controllo toglie il segno a chi non è più fermo da tutto il periodo (verifica: `BeneficiaryRetentionIT`)
- [x] 1.4 Dati finti: «Demo Nove», registrato 11 anni fa, con la scheda modificata da poco

## 2. Frontend

- [x] 2.1 Testi della conservazione con i 10 anni (verifica: test)

## 3. Documenti, prove e verifiche

- [x] 3.1 `docs/security/conservazione-dati.md` con la regola e il motivo; README e ASVS allineati
- [x] 3.2 Collaudo T-50 in `docs/test/collaudo.md`; `RETENTION_CRON` ogni 2 minuti nel collaudo
- [x] 3.3 `./mvnw verify`; `pnpm lint`, `format:check`, `test --run`, `build`
